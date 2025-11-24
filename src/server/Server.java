package server;

import gui.ServerWindow;
import util.Dijkstra;
import util.WeightedGraph;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class Server 
{
	private ServerWindow serverWindow;		//add the serverGUI
	protected final static int port = 2022; // create the server's port
	private Socket connection;  // connect with client
	private ServerSocket socket; // server socket to receive client's message
	private List<String> clientList = new ArrayList<String>();	//the List stored all clients' ID
	private Map<String,ServerReadThread> readThreadMap = new HashMap<String,ServerReadThread>();	//the map stored all ServerReadThreads and their clientID
	private Map<String,String> ClientPort = new HashMap<String,String>(); // the map stored all clients and their ports
	private Map<String,Integer> clientDistance = new HashMap<String, Integer>(); // store the distance between client and server
	private Map<String,Integer> clientToClientDistance = new HashMap<String,Integer>();

	public void createConnect()
	{
		try {
			// create serverSocket
			socket = new ServerSocket(port);
			serverWindow.setReceive("Server Initialized.");	//inform the user the server has open a socket
			while(true)	//suppose that the server will never be closed
			{
				// waiting for user to connect
				connection = socket.accept();
				serverWindow.setReceive("Connected to a new client");	//inform a new connection has been built
				BufferedInputStream bis = new BufferedInputStream(connection.getInputStream());
				// user buffer to get client's id
				InputStreamReader isr = new InputStreamReader(bis, "UTF-8");
				BufferedReader br = new BufferedReader(isr);
				String clientAllInfo = br.readLine();
				String[] strings = clientAllInfo.split("//");
				String clientID = strings[0]; // get Client id
				String clientPortStr = strings[1];  // get Client port number
				String distance = strings[2];
				int distanceNum = Integer.parseInt(distance);

				System.out.println("distanceNum  "+distanceNum);
				clientDistance.put(clientID,distanceNum);// add the distance between server and client into the hashmap

				for (int i=0; i<clientList.size(); i++){
					String clientToClient= clientID +"///"+ clientList.get(i);
					int distanceToClient =  (int)(Math.random()*10);
					clientToClientDistance.put(clientToClient,distanceToClient);
					System.out.println(i+"  "+clientToClient+"  "+distanceToClient);
				}
				
				broadcast(null, clientID + " joined in.");		//inform all the client users in the system that a new client has join in the chat group
				clientList.add(clientID);	//add the latest client's ID to the clientList
				serverWindow.setClientList(clientID);  // add new client id in server's window
				serverWindow.setReceive(clientID + " joined in.");		//show information on the server's screen
				//create a new read thread to solve a specific client
				ServerReadThread readThread = new ServerReadThread(serverWindow, connection, this, clientID);
				readThreadMap.put(clientID, readThread); // add the clientID and the server readThread into the readThreadMap
				ClientPort.put(clientID,clientPortStr); // add the client's id and port number
				readThread.start();
			}
		} catch (IOException f) {
			serverWindow.warning("IOException: " + f);
		}
	}
	
	//command {BROADCAST - {content}} 
	public void broadcast(String requestClientID, String content) {
		if(!clientList.isEmpty()) {  // determine whether there is client connecting with server
			for(String clientID:clientList) { // send message to every client except the client that do this command
				if(!clientID.equals(requestClientID)) {
					// find the thread between server and client
					ServerReadThread clientReadThread = readThreadMap.get(clientID);
					// create write clientThread between server and client
					ServerWriteThread clientThread = new ServerWriteThread(clientReadThread,content);
					clientThread.start();
				}
			}
			// show the message has been broadcast successfully
			serverWindow.setReceive("Message \""+ content +"\" Has Been Broadcast.");	// show the message has been broadcast successfully
		}
	}
	
	//command {stop}
	public void stop(String requestClientID)
	{
		// find the thread between server and client
		ServerReadThread clientReadThread = readThreadMap.get(requestClientID);
		// create the writeThread between server write thread
		ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread,  "Stop From Server");
		// reset flag
		clientReadThread.setFlag(false);
		clientWriteThread.start();
		// remove client information from readThreadMap, clientList and requestClientID
		readThreadMap.remove(requestClientID);
		clientList.remove(requestClientID);
		ClientPort.remove(requestClientID); //
		serverWindow.freshClientList(clientList); // reset clientList in server Window
	}
	
	//command {LIST} 
	public void listClient(String requestClientID)
	{
		if(!clientList.isEmpty())
		{
			String content = "The List Of ClientIDs Connect To System:";
			for(String clientID:clientList)
				// show every client
				content += ("\n" + clientID);
			content += "\n";
			// find the thread between server and client
			ServerReadThread clientReadThread = readThreadMap.get(requestClientID);
			ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread, content);
			clientWriteThread.start();
		}
	}
	
	//command {KICK - ID}
	public void kickClient(String requestClientID, String clientID)
	{
		if(!readThreadMap.containsKey(clientID)) {
			// when the client does not connect to the server
			// find the thread between server and client
			ServerReadThread clientReadThread = readThreadMap.get(requestClientID);
			ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread, "Warning: No Such Client!");
			clientWriteThread.start();
		}
		else {
			// find the thread between server and client
			ServerReadThread targetReadThread = readThreadMap.get(clientID);
			ServerWriteThread targetWriteThread = new ServerWriteThread(targetReadThread, "Sorry, You Have Been Kicked Off From The System.");
			targetReadThread.setFlag(false);
			targetWriteThread.start();
			// remove client from readThreadMap, clientList, ClientPort
			readThreadMap.remove(clientID);
			clientList.remove(clientID);
			ClientPort.remove(clientID);
			serverWindow.freshClientList(clientList);
		}
	}
	
	//command {STATS - ID}
	public void statsClient(String requestClientID, String clientID) {
		if(!readThreadMap.containsKey(clientID)) {
			// find the thread between server and client
			ServerReadThread clientReadThread = readThreadMap.get(requestClientID);
			ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread, "Warning: No Such Client!");
			clientWriteThread.start();
		} else {
			// find the thread between server and client
			ServerReadThread targetThread = readThreadMap.get(clientID);
			List<String> message = targetThread.pullMessage(); // message record every commands
			String content = "The Commands Sended By " + clientID + ":";
			for(String command:message)
				// show every command
				content += ("\n" + command);
			content += "\n";
			// find the thread between server and client
			ServerReadThread clientReadThread = readThreadMap.get(requestClientID);
			ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread, content);
			clientWriteThread.start();
		}
	}
	
	//send message to a specific client
	public void send(String clientID, String message)
	{

		// find the thread between server and client
		ServerReadThread clientReadThread = readThreadMap.get(clientID);
		ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread, message);
		clientWriteThread.start();
	}

	public void showMessage(String fromClientID,String toClientID, String message){ //message is client's pure message, clientId is not in it
		// find the thread between server and client
		ServerReadThread clientReadThread = readThreadMap.get(fromClientID);
		String portClient = findPort(toClientID);
		// add "@@" to tell server that the client need the other client's port number
		ServerWriteThread clientWriteThread = new ServerWriteThread(clientReadThread,"@@"+fromClientID+"##"+portClient+"//"+message);
		clientWriteThread.start();
		message = message.split("\n")[1];
		// show it on the screen
		serverWindow.setReceive("Message "+message+" was sent by "+fromClientID+" to "+toClientID);
	}

	public void multicast(String clientID, String message){
		WeightedGraph weightedGraph = new WeightedGraph(1+clientList.size());// the size is the serverNum(which is 1) + clientNum
		weightedGraph.setLabel(0,"server");
		// add the server into the weight graph
		for (int i=1; i<clientList.size()+1;i++){
			weightedGraph.setLabel(i,clientList.get(i-1));
			System.out.println(i+"   "+clientID);
		}// add every client to the weight graph
		Iterator<Map.Entry<String,Integer>> iterator = clientToClientDistance.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<String, Integer> entry = iterator.next();
			String from = entry.getKey().split("///")[0];
			String to = entry.getKey().split("///")[1];
			int fromVertex = weightedGraph.getVertex(from);
			int toVertex = weightedGraph.getVertex(to);
			weightedGraph.addEdge(fromVertex,toVertex,entry.getValue());
		}// add every distance between client to the graph
		Iterator<Map.Entry<String,Integer>> iteratorServer = clientDistance.entrySet().iterator();
		while (iteratorServer.hasNext()) {
			Map.Entry<String, Integer> entry = iteratorServer.next();
			String to = entry.getKey();
			int toVertex = weightedGraph.getVertex(to);
			weightedGraph.addEdge(0,toVertex,entry.getValue());
		}// add every distance between client and server to the graph
		HashMap<Integer,Integer> all= new HashMap<>();
		for (int i=0; i<weightedGraph.size();i++) {// without server
			final int[] pred = Dijkstra.dijkstra(weightedGraph, 0);
			int temp = Dijkstra.printPath(weightedGraph, pred,0,i);
			all.put(i,temp);
		} // find the shortest path
		List<Map.Entry<Integer,Integer>> list = new ArrayList<>(all.entrySet());
		Collections.sort(list,new Comparator<Map.Entry<Integer, Integer>>() {
			@Override
			public int compare(Map.Entry<Integer, Integer> o1, Map.Entry<Integer, Integer> o2) {
				return o1.getValue()-o2.getValue();
			}
		});
		int[] arr = new int[all.size()];
		Iterator<Map.Entry<Integer, Integer>> iter = list.iterator();
		int index=0;
		while(iter.hasNext()){
			Map.Entry<Integer, Integer> item = iter.next();
			arr[index]=item.getKey();
			index++;
		}
		if (weightedGraph.size()%2==0){
			for (int i=1;i<weightedGraph.size()/2;i++){
				String client = (String) weightedGraph.getLabel(arr[i]);
				send(client,clientID+" multicast "+message);
			}
		} else{
			for (int i=1;i<(weightedGraph.size()+1)/2;i++){
				String client = (String) weightedGraph.getLabel(arr[i]);
				send(client,message);
			}
		}
	}

	public String findPort(String toClientID){
		String portClientStr="";
		// use for loop to find the port of client
		for (String clientID : ClientPort.keySet()) {
			if (clientID.equals(toClientID)){
				portClientStr = ClientPort.get(clientID);
			}
		}
		return portClientStr;
	}

	public static void main(String[] args) 
	{
		Server server = new Server();
		// add the serverWindow
		server.serverWindow = new ServerWindow(server);
		server.serverWindow.setVisible(true);
		server.createConnect();
	}
}
