package server;

import gui.ServerWindow;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class ServerWriteThread extends Thread 
{
	private ServerReadThread serverReadThread;
	private ServerWindow serverWindow;  // add serverWindow
	private Socket connection;
	private String content = "";  //the content is the message send to the client

	public ServerWriteThread(ServerReadThread Thread,  String message) {
		this.serverReadThread = Thread;
		this.serverWindow = serverReadThread.getServerWindow();
		this.connection = serverReadThread.getSocket();
		this.content = message;
	}
	
	public Socket getSocket()
	{
		return connection;
	}
	
	public void setContent(String s)
	{
		this.content = s;
	}
	
	public void run() 
	{
		String[] lines = content.split("\n");
		//if the message has more than one line, than separate it and send every line
		if(!content.isEmpty())	{  //if there is a message to send than run the WriteThread
			try {
				// user buffer to output the message
				BufferedOutputStream bos = new BufferedOutputStream(connection.getOutputStream());
				OutputStreamWriter osw = new OutputStreamWriter(bos, "US-ASCII");
				PrintWriter pw = new PrintWriter(osw, true);
				for(String line:lines){
					pw.println(line); // user printWriter to add every line of message
				}
				pw.println("@end");// tell the client that the message is ended
			} catch (UnknownHostException u) {
				serverWindow.warning("UnknownHostException:" + u);
			} catch (IOException f) {
				serverWindow.warning("IOException: " + f);
			}
			content = "";		//after the message been sent set the content to empty
		}
	}
}
