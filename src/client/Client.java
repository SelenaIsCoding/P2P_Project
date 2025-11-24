package client;

import gui.ClientWindow;
import org.w3c.dom.ls.LSOutput;

import java.io.*;
import java.net.*;

public class Client {

    private ClientWindow clientWindow;    //add the clientGUI
    private String host = "localhost"; // default host name
    int port = 2022; // the server's port
    private String id = "Client" + (new java.util.Date().getTime());    // use the date time to create a unique client name
    int portClient = Integer.parseInt(id.substring(id.length() - 4));
    // use the last four number to create a unique client port to create a server socket
    private Socket connection; // the socket which is used to connect with server
    private Socket clientConnect; // the socket which is used to connect another client's server socket
    private ServerSocket serverSocket; // the server socket which is used to receive other client's message
    private volatile boolean flag = true;    //this flag is the switch to control on what time the readThread should die
    private Thread writeThread;  //the thread to write message to the socket and send to the server
    private Thread readThread;    //the thread to read message from the socket
    private int distanceToServer = (int)(Math.random()*10);

    public boolean getFlag() {
        return flag;
    }

    public String getPortClient(){return ""+portClient;}
    public void createConnect() {
        try {
            InetAddress address = InetAddress.getByName(host); // an InetAddress object address containing the host name/IP address pair
            // create the socket to connect with the server
            connection = new Socket(address, port);
            // user buffer to send message to server by using socket
            BufferedOutputStream bos = new BufferedOutputStream(connection.getOutputStream());
            OutputStreamWriter osw = new OutputStreamWriter(bos, "US-ASCII");
            PrintWriter pw = new PrintWriter(osw, true);  // use printWriter to transfer the outputStream
            String idMessage = id +"//"+portClient+"//"+distanceToServer; // use "//" to split the id and users port to the server
            pw.println(idMessage);  //send the clientID and port to the server and server will record it
            clientWindow.setReceive("Connected to Server.");        //inform the client that the connection has made
            createReadThread(connection);            //create the thread for getting message from the server

            System.out.println("client: distance to server "+distanceToServer);

            // create serverSocket in client so that client can receive message from another client, and implement p2p
            serverSocket = new ServerSocket(portClient);
            clientConnect = serverSocket.accept(); // wait for receive message from another client
            createReadThread(clientConnect);   //create the thread for getting message from the client



        } catch (UnknownHostException u) {
            clientWindow.warning("UnknownHostException" + u);
        } catch (IOException f) {
            clientWindow.warning("IOException: " + f);
        }
    }

    // create a thread that can write to server and client, the parameter socket confirm the message's destination
    public void createWriteThread(String message,Socket socket) {
        String[] content = message.split("\n");  //if the message has more than one line, than separate it and send every line
        writeThread = new Thread() {
            public void run() {
                try {
                    BufferedOutputStream bos = new BufferedOutputStream(socket.getOutputStream());
                    OutputStreamWriter osw = new OutputStreamWriter(bos, "US-ASCII");
                    PrintWriter pw = new PrintWriter(osw, true);
                    // send the buffer tp the socket
                    for (String line : content) {
                        pw.println(line);
                        // Add each line to the printWriter
                    }
                    pw.println("@end"); // add "@end" at the end to show server or client the message is end
                } catch (UnknownHostException u) {
                    clientWindow.warning("UnknownHostException:" + u);
                } catch (IOException f) {
                    clientWindow.warning("IOException: " + f);
                }
            }
        };
        writeThread.start();
    }

    // create a thread that can rend message from server and client, the parameter socket confirm the message's source
    public void createReadThread(Socket socket) {
        readThread = new Thread() {
            public void run() {
            while (flag) {            //this flag is the switch to control on what time the readThread should die
                    try {
                        BufferedInputStream bis = new BufferedInputStream(socket.getInputStream());
                        // user BufferedInputStream to get buffer from socket
                        InputStreamReader isr = new InputStreamReader(bis, "UTF-8");
                        BufferedReader br = new BufferedReader(isr);
                        String line = br.readLine();
                        String message = "";   //store the whole information in a string called message
                        while (!line.equals("@end")) { //  determine whether the message is end
                            message += line + "\n";
                            line = br.readLine();
                            // change message type to a String, add every line in the
                        }
                        message = message.substring(0, message.length() - 1);
                        // user the message to determine which action will be done next
                        if (message != null && message.charAt(0)!='@' && message.charAt(1)!='@' && message.charAt(2)!='@')
                            // if message begin without "@", then it is sent by server
                            clientWindow.setReceive("BackMessage:\n" + message);    //show the information got from server to the client's screen
                        if (message.equals("Sorry, You Have Been Kicked Off From The System."))
                            // if message is "Sorry, You Have Been Kicked Off From The System.", then the user is kicked by another client
                            kickStop();//the action match to the kick event
                        if (message.charAt(0)=='@' && message.charAt(1)=='@' && message.charAt(2)!='@') {
                            // if the message begin with "@@", that means the message is stored client's port
                            String getPortTemp = message.split("@@")[1];
                            String getPort = getPortTemp.split("//")[0].split("##")[1];
                            String getId = getPortTemp.split("//")[0].split("##")[0];
                            String getMessage = getPortTemp.split("//")[1];
                            // port is the port number, message is the message that client want to send to another client
                            messageToClient(getMessage,getPort,getId);
                        }
                        if (message != null && message.charAt(0)=='@'&& message.charAt(1)=='@'&& message.charAt(2)=='@'){
                            // if the message begin with "@@@", that means the message is sent by another client
                            String show = message.replaceFirst("@@@\n","").trim();
                            String showMessage = show.split("//")[0];
                            String showID = show.split("//")[1];
                            clientWindow.setReceive(showID +" send to you message: "+showMessage);
                        }
                    } catch (SocketException s) {
                        clientWindow.warning("SocketException:" + s);
                    } catch (IOException f) {
                        clientWindow.warning("IOException: " + f);
                    }
                }
            }
        };
        readThread.start();
    }

    // command {MESSAGE -ID}
    public void messageToClient(String getMessage, String getPort,String getId) throws IOException {
        clientConnect = new Socket(host, Integer.parseInt(getPort));
        // create a new socket for client to client
        createWriteThread("@@@"+getMessage+"//"+getId, clientConnect);
        // send message to another client directly
    }

    //the action for client to send message to the server
    public void send(String message) {
        if (flag) {
            // only when the readThread exist the function can be effective
            createWriteThread(message,connection);
            clientWindow.setReceive("Your Message Has Been Sended.");
        }
    }

    // this function was used to send message to server so that the command information can be shown in server window
    // this function was also used to ask server to provide client's port
    public void message(String toClientID, String message){
        if (flag) {
            createWriteThread("@message" + id + ":\n" + toClientID + "//" + message, connection);
            System.out.println("@message" + id + ":\n" + toClientID + "//" + message);
            clientWindow.setReceive("Your Message has been sent to " + toClientID);
        }
    }

    // command {MULTICAST -{content}}
    public void multicast(String message){
        if (flag) {
            createWriteThread("@multicast" + message, connection);
            clientWindow.setReceive("Your message Has Been Multicasted.");
        }
    }

    // command {BROADCAST - {content}}
    // use "@broadcast" to tell server the next action
    public void broadcast(String message) {
        if (flag) {
            createWriteThread("@broadcast" + id + ":\n" + message, connection);
            clientWindow.setReceive("Your Message Has Been Broadcast.");
        }
    }

    // command {STOP}
    public void stop() {
        if (flag) {
            // use "@stop" to tell server the next action
            createWriteThread("@stop", connection);
            flag = false;
            while (readThread.isAlive())
                ;
            closeSocket();
        }
    }

    // command {LIST}
    public void list() {
        // use "@list" to tell server the next action
        if (flag)
            createWriteThread("@list", connection);
    }

    // command {KICK - ID}
    public void kick(String id) {
        if (flag)
            // use "@kick" to tell server the next action
            createWriteThread("@kick" + id, connection);
    }

    public void kickStop() {
        // use "kick off" to tell server the next action
        createWriteThread("kick off", connection);
        flag = false;
    }

    // command {STATS - ID}
    public void stats(String id) {
        if (flag)
            // use "@stats" to tell server the next action
            createWriteThread("@stats" + id, connection);
    }

    // close the socket connection between client and server
    public void closeSocket() {
        try {
            connection.close();
        } catch (IOException f) {
            clientWindow.warning("IOException:" + f);
        }
    }

    // change the status of the readThread in order to close that thread
    public void setFlag(boolean f) {
        flag = f;
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.clientWindow = new ClientWindow(client.id, client);
        client.clientWindow.setVisible(true);   //add the window for client
        client.createConnect();  //connect to the server and create a serverSocket waiting for connect
    }
}
