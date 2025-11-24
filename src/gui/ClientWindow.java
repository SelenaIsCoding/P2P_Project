package gui;

import client.Client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ClientWindow extends JFrame 
{
	private Client client;
	private static final long serialVersionUID = 1L;
	private  JLabel jlClientPort;
	private JTextField tfClientPort;
	private JPanel contentPane;
	private JButton buttonSend;
	private JButton buttonBroadcast;
	private JButton buttonList;
	private JButton buttonStop;
	private JButton buttonKick;
	private JButton buttonStats;
	private JButton buttonMessage;
	private JLabel labelMessageID;
	private JLabel labelKickId;
	private JLabel labelStats;
	private JTextField textFieldKickId;
	private JTextField textFieldStatsId;
	private JTextField textFieldMessageId;
	private JTextArea textAreaReceive;
	private JTextArea textAreaSend;
	private JButton buttonMulticast;
	
	//add the received message to the client's screen
	public void setReceive(String message)
	{
		textAreaReceive.append(message + "\n");
	}

	//add click event to the "Multicast" button, to send message to server
	private void setLstMulticast(){
		ActionListener lstMulticast = new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				String message =  textAreaSend.getText();
				if(message.isEmpty()){
					JOptionPane.showMessageDialog(rootPane,"Empty Message!", "Warning", JOptionPane.WARNING_MESSAGE);
				} else {
					client.multicast(message);
					textAreaSend.setText("");
				}
			}
		};
		buttonMulticast.addActionListener(lstMulticast);
	}
	//add click event to the "Send" button, to send message to server
	private void setLstSend() {
		ActionListener lstSend = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String message = textAreaSend.getText();
				if(message.isEmpty()) {
					JOptionPane.showMessageDialog(rootPane, "Empty Message!", "Warning", JOptionPane.WARNING_MESSAGE);
				} else {
					client.send(message);
					textAreaSend.setText("");
				}
			}			
		};
		buttonSend.addActionListener(lstSend);
	}
	//add click event to the "Broadcast" button
	private void setLstBroadcast() {
		ActionListener lstBroadcast = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String message = textAreaSend.getText();
				if(message.isEmpty()) {
					JOptionPane.showMessageDialog(rootPane, "Empty Message!", "Warning", JOptionPane.WARNING_MESSAGE);
				} else {
					client.broadcast(message);
					textAreaSend.setText("");
				}
			}			
		};
		buttonBroadcast.addActionListener(lstBroadcast);
	}
	//add click event to the "List" button
	private void setLstList() {
		ActionListener lstList = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) 
			{
				client.list();	
			}			
		};
		buttonList.addActionListener(lstList);
	}
	//add click event to the "Stop" button
	private void setLstStop() {
		ActionListener lstStop = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) 
			{
				client.stop();
			}			
		};
		buttonStop.addActionListener(lstStop);
	}
	//add click event to the "Kick" button
	private void setLstKick() {
		ActionListener lstKick = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String id = textFieldKickId.getText();
				if(id.isEmpty()) {
					JOptionPane.showMessageDialog(rootPane, "You Have Not Enter A Client ID!", "Warning", JOptionPane.WARNING_MESSAGE);
				} else {
					client.kick(id);
					textFieldKickId.setText("");
				}
			}			
		};
		buttonKick.addActionListener(lstKick);
	}
	//add click event to the "Stats" button
	private void setLstStats() {
		ActionListener lstStats = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String id = textFieldStatsId.getText();
				if(id.isEmpty()) {
					JOptionPane.showMessageDialog(rootPane, "You Have Not Enter A Client ID!", "Warning", JOptionPane.WARNING_MESSAGE);
				} else {
					client.stats(id);
					textFieldStatsId.setText("");
				}
			}			
		};
		buttonStats.addActionListener(lstStats);
	}


	private void setLstMessage(){
		ActionListener lstMessage = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String toID = textFieldMessageId.getText();
				if (toID.isEmpty()){
					JOptionPane.showMessageDialog(rootPane,"You Have Not Enter A Client ID!","Warning", JOptionPane.WARNING_MESSAGE);
				} else {
					String message = textAreaSend.getText();
					if (message.isEmpty()){
						JOptionPane.showMessageDialog(rootPane, "You Can Not Broadcast An Empty Message!", "Warning", JOptionPane.WARNING_MESSAGE);
					}else {
						try {
							client.message(toID,message);
						} catch (Exception ex) {
							throw new RuntimeException(ex);
						}
						textAreaSend.setText("");
					}
				}
			}
		};
		buttonMessage.addActionListener(lstMessage);
	}

	//show warning dialog to the user
	public void warning(String info) {
		JOptionPane.showMessageDialog(rootPane, info, "Warning", JOptionPane.WARNING_MESSAGE);
		client.setFlag(false);
	}

	public ClientWindow(String id, Client client) {
		// the basic setting about the looking of element in the client window
		this.client = client;
		// set close
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 700, 800);
		setTitle(id);
		contentPane = new JPanel();
		contentPane.setForeground(SystemColor.textHighlight);
		contentPane.setBackground(new Color(250, 235, 215));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		// bottom four button
		// send button
		buttonSend = new JButton("Send");
		buttonSend.setFont(new Font("Arial", Font.BOLD, 25));
		buttonSend.setBounds(518, 701, 150, 40);
		contentPane.add(buttonSend);
		// broadcast button
		buttonBroadcast = new JButton("Broadcast");
		buttonBroadcast.setFont(new Font("Arial", Font.BOLD, 25));
		buttonBroadcast.setBounds(354, 701, 150, 40);
		contentPane.add(buttonBroadcast);
		// list button
		buttonList = new JButton("List");
		buttonList.setFont(new Font("Arial", Font.BOLD, 25));
		buttonList.setBounds(190, 701, 150, 40);
		contentPane.add(buttonList);
		// stop button
		buttonStop = new JButton("Stop");
		buttonStop.setFont(new Font("Arial", Font.BOLD, 25));
		buttonStop.setBounds(14, 701, 100, 40);
		contentPane.add(buttonStop);
		// port
		jlClientPort = new JLabel("Client-Port: ");
		jlClientPort.setFont(new Font("Arial", Font.BOLD, 25));
		jlClientPort.setBounds(14, 16, 180, 30);
		contentPane.add(jlClientPort);
		// port textfield
		tfClientPort = new JTextField();
		tfClientPort.setFont(new Font("Arial", Font.PLAIN, 20));
		tfClientPort.setBounds(228, 13, 256, 40);
		contentPane.add(tfClientPort);
		tfClientPort.setColumns(10);
		tfClientPort.setText(client.getPortClient());
		// kick
		labelKickId = new JLabel("Kick-ID:");
		labelKickId.setFont(new Font("Arial", Font.BOLD, 25));
		labelKickId.setBounds(14, 416, 120, 30);
		contentPane.add(labelKickId);

		textFieldKickId = new JTextField();
		textFieldKickId.setFont(new Font("Arial", Font.PLAIN, 20));
		textFieldKickId.setBounds(128, 413, 336, 40);
		contentPane.add(textFieldKickId);
		textFieldKickId.setColumns(10);

		buttonKick = new JButton("Kick");
		buttonKick.setFont(new Font("Arial", Font.BOLD, 25));
		buttonKick.setBounds(518, 411, 150, 40);
		contentPane.add(buttonKick);

		// state
		labelStats = new JLabel("Stats-ID:");
		labelStats.setFont(new Font("Arial", Font.BOLD, 25));
		labelStats.setBounds(14, 363, 150, 30);
		contentPane.add(labelStats);

		textFieldStatsId = new JTextField();
		textFieldStatsId.setFont(new Font("Arial", Font.PLAIN, 20));
		textFieldStatsId.setColumns(10);
		textFieldStatsId.setBounds(138, 360, 326, 40);
		contentPane.add(textFieldStatsId);

		buttonStats = new JButton("Stats");
		buttonStats.setFont(new Font("Arial", Font.BOLD, 25));
		buttonStats.setBounds(518, 358, 150, 40);
		contentPane.add(buttonStats);


		// message
		labelMessageID = new JLabel("Message-ID:");
		labelMessageID.setFont(new Font("Arial", Font.BOLD, 25));
		labelMessageID.setBounds(14, 469, 200, 30);
		contentPane.add(labelMessageID);

		textFieldMessageId = new JTextField();
		textFieldMessageId.setFont(new Font("Arial", Font.PLAIN, 20));
		textFieldMessageId.setColumns(10);
		textFieldMessageId.setBounds(178, 466, 286, 40);
		contentPane.add(textFieldMessageId);

		buttonMessage = new JButton("Message");
		buttonMessage.setFont(new Font("Arial", Font.BOLD, 25));
		buttonMessage.setBounds(518, 464, 150, 40);
		contentPane.add(buttonMessage);

		// bottom sending textarea
		textAreaSend = new JTextArea();
		textAreaSend.setFont(new Font("Arial", Font.PLAIN, 25));
		JScrollPane jspSend = new JScrollPane(textAreaSend);
		jspSend.setBounds(14, 549, 654, 139);
		jspSend.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		contentPane.add(jspSend);

		// top receiving textarea
		textAreaReceive = new JTextArea();
		textAreaReceive.setBackground(SystemColor.control);
		textAreaReceive.setFont(new Font("Arial", Font.BOLD, 20));
		textAreaReceive.setEditable(false);
		JScrollPane jspReceive = new JScrollPane();
		jspReceive.setViewportView(textAreaReceive);
		jspReceive.setBounds(14, 63, 654, 277);
		jspReceive.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		contentPane.add(jspReceive);
		
		JLabel lblEnterMessage = new JLabel("Enter Message:");
		lblEnterMessage.setForeground(Color.BLACK);
		lblEnterMessage.setFont(new Font("Arial", Font.ITALIC, 20));
		lblEnterMessage.setBounds(14, 516, 300, 20);
		contentPane.add(lblEnterMessage);

		buttonMulticast = new JButton("Multicast");
		buttonMulticast.setFont(new Font("Arial", Font.BOLD, 25));
		buttonMulticast.setBounds(400, 516, 300, 40);
		contentPane.add(buttonMulticast);

		addWindowListener(new WindowAdapter() 
		{
			public void windowClosing(WindowEvent e) 
			{
				client.stop();
			}
		
		});
		
		setLstSend();
		setLstBroadcast();
		setLstList();
		setLstStop();
		setLstKick();
		setLstStats();
		setLstMessage();
		setLstMulticast();
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					// default client window title is "client ID"
					ClientWindow frame = new ClientWindow("client ID",null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
}
