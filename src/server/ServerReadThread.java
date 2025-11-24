package server;

import gui.ServerWindow;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;

public class ServerReadThread extends Thread 
{
	private Server parent;	//the parent thread which create this child read thread
	private ServerWindow serverWindow;  // add the server window
	private String clientID;  //the client handled by this thread
	private boolean flag;	//this flag is the switch to control on what time the readThread should die
	private Socket connection;	//the connection to the client's socket
	private List<String> messageList = new ArrayList<String>();	//the list stores all the command message

	public ServerReadThread(ServerWindow serverWindow, Socket connection,Server parent,String clientID) 
	{
		this.serverWindow = serverWindow;
		this.connection = connection;
		this.clientID = clientID;
		this.flag = true;
		this.parent = parent;
	}
	
	//change the status of the readThread for close it
	public void setFlag(boolean type)
	{
		flag = type;
	}
	
	//get the status of the readThread
	public boolean getFlag()
	{
		return flag;
	}
	
	//get the socket connects to client
	public Socket getSocket()
	{
		return connection;
	}
	
	public ServerWindow getServerWindow()
	{
		return serverWindow;
	}
	
	//store the message into list
	public void putMessage(String message)
	{
		this.messageList.add(message);
	}
	
	//get all the command message from the list
	public List<String> pullMessage()
	{
		return messageList;
	}
	
	public void run() 
	{
		while(flag && !connection.isClosed())	//this flag is the switch to control on what time the readThread should die
		{
			try {
				// use Buffer to get client message
				BufferedInputStream bis = new BufferedInputStream(connection.getInputStream());
				InputStreamReader isr = new InputStreamReader(bis, "UTF-8");
				BufferedReader br = new BufferedReader(isr);
				String line = br.readLine();
				String message = "";	//store the whole information in a string called message
				while(!line.equals("@end")) { // find the end of the line
					message += line + "\n";
					line = br.readLine();
				}
				message = message.substring(0, message.length() - 1);	
				serverWindow.setReceive(clientID + ":\n" + message);  //show the message from client to the screen
				if(message != null && message.charAt(0) == '@')	{ //if the message is a command, then decide which method should be used
					commandType(message); //decide which command it is
				}
			} catch (SocketException s) {
				serverWindow.warning("SocketException:" + s);
			} catch (IOException f) {
				serverWindow.warning("IOException: " + f);
			}
		}
	}
	
	//this will judge which type the command sent by the client is
	public void commandType(String command)
	{
		if(command.equals("@stop"))
		{
			putMessage(command);	//store the message into the messageList
			parent.stop(clientID);
			parent.broadcast(clientID, clientID + " Has Left The System.");		//broadcast to all remain clients in the system
		}
		else if(command.startsWith("@broadcast"))
		{
			putMessage(command);
			parent.broadcast(clientID, command.replaceFirst("@broadcast", "").trim());	//broadcast to all clients in the system about the message
		}
		else if(command.equals("@list"))
		{
			putMessage(command);
			parent.listClient(clientID);
		}
		else if(command.startsWith("@kick"))
		{
			putMessage(command);
			String kickClientId = command.replaceFirst("@kick", "").trim();
			parent.kickClient(clientID, kickClientId);
			parent.broadcast(kickClientId, kickClientId + " Has Been Kick Off The System.");	//broadcast to all remain clients in the system
		}
		else if(command.startsWith("@stats"))
		{
			putMessage(command);
			parent.statsClient(clientID, command.replaceFirst("@stats", "").trim());			//return all the command sentences sended by the client
		}
		else if (command.startsWith("@message")){
			// make the command looks like "from -> to : message" from
			String commandTemp = command.replaceFirst(":","->").trim();
			String[] strings = commandTemp.split("//");
			String commandLine = strings[0]+ ": "+strings[1];
			putMessage(commandLine);
			String messageAll = command.replaceFirst("@message","").trim();
			String AllClient = messageAll.split("//")[0];
			String toClient = AllClient.split(":\n")[1];
			String message = messageAll.split("//")[1];
			parent.showMessage(clientID, toClient,"\n"+message);// message here does not contain clientID
		} else if (command.startsWith("@multicast")){
			System.out.println("@multicast,server");
			putMessage(command);
			parent.multicast(clientID, command.replaceFirst("@multicast","").trim());
			System.out.println("");
		}
	}
}
