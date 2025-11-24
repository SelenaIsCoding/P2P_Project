package gui;

import server.Server;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ServerWindow extends JFrame 
{
	private Server server;
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JLabel labelEnterMessage;
	private JLabel labelClientList;
	private JTextArea textAreaReceive;
	private JTextArea textAreaSend;
	private JTextArea textAreaClientList;
	private JTextField textFieldClientID;
	private JButton buttonSend;
	
	//add the received message to the server's screen
	public void setReceive(String message)
	{
		textAreaReceive.append(message + "\n");
	}
	//add the latest client into the ClientList show on the screen
	public void setClientList(String clientID)
	{
		textAreaClientList.append(clientID + "\n");
	}
	//fresh the ClientList after any client's leaving
	public void freshClientList(List<String> clientList) {
		textAreaClientList.setText("");
		for(String clientID:clientList)
			textAreaClientList.append(clientID + "\n");
	}
	//show warning dialog to the user
	public void warning(String info) {
		JOptionPane.showMessageDialog(rootPane, info, "Warning", JOptionPane.WARNING_MESSAGE);
	}
	//add click event to the "Send" button
	public void setLstSend() {
		ActionListener lstSend = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String clientID = textFieldClientID.getText();
				String message = textAreaSend.getText();
				if(clientID.isEmpty())
					JOptionPane.showMessageDialog(rootPane, "You Have Not Enter A Client ID!", "Warning", JOptionPane.WARNING_MESSAGE);
				else if(message.isEmpty())
					JOptionPane.showMessageDialog(rootPane, "Empty Message!", "Warning", JOptionPane.WARNING_MESSAGE);
				else {
					server.send(clientID, message);
					textAreaSend.setText("");
				}
			}			
		};
		buttonSend.addActionListener(lstSend);
	}

	public ServerWindow(Server server) {
		this.server = server;
		setTitle("Server");
		setBackground(SystemColor.inactiveCaptionBorder);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 700, 700);
		contentPane = new JPanel();
		contentPane.setForeground(SystemColor.textHighlight);
		contentPane.setBackground(new Color(250, 235, 215));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		textAreaReceive = new JTextArea();
		textAreaReceive.setBackground(SystemColor.control);
		textAreaReceive.setFont(new Font("Arial", Font.BOLD, 20));
		textAreaReceive.setEditable(false);
		JScrollPane jspReceive = new JScrollPane();
		jspReceive.setBounds(14, 13, 420, 380);
		jspReceive.setViewportView(textAreaReceive);
		jspReceive.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		contentPane.add(jspReceive);

		labelClientList = new JLabel("Client List");
		labelClientList.setForeground(Color.BLACK);
		labelClientList.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 20));
		labelClientList.setBounds(497, 13, 130, 20);
		contentPane.add(labelClientList);

		textAreaClientList = new JTextArea();
		textAreaClientList.setFont(new Font("Arial", Font.PLAIN, 20));
		textAreaClientList.setEditable(false);
		JScrollPane jspClientList = new JScrollPane(textAreaClientList);
		jspClientList.setBounds(448, 40, 220, 353);
		jspClientList.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		contentPane.add(jspClientList);

		labelEnterMessage = new JLabel("Send To Client:");
		labelEnterMessage.setForeground(Color.BLACK);
		labelEnterMessage.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 20));
		labelEnterMessage.setBounds(14, 416, 130, 20);
		contentPane.add(labelEnterMessage);

		textFieldClientID = new JTextField();
		textFieldClientID.setFont(new Font("Arial", Font.PLAIN, 25));
		textFieldClientID.setBounds(148, 406, 520, 40);
		contentPane.add(textFieldClientID);
		textFieldClientID.setColumns(10);

		textAreaSend = new JTextArea();
		textAreaSend.setFont(new Font("Arial", Font.PLAIN, 25));
		JScrollPane jspSend = new JScrollPane(textAreaSend);
		jspSend.setBounds(14, 459, 654, 128);
		jspSend.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		contentPane.add(jspSend);

		buttonSend = new JButton("Send");
		buttonSend.setFont(new Font("Arial", Font.BOLD, 25));
		buttonSend.setBounds(518, 600, 150, 40);
		contentPane.add(buttonSend);
		
		setLstSend();
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ServerWindow frame = new ServerWindow(null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
}
