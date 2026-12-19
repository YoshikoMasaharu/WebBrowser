package com.main.webbrowser;

import java.io.Serial;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;

public class TabHeader extends JPanel {
	@Serial
	static final long serialVersionUID = 1L;
	
	private final JLabel titleLabel = new JLabel();
	
	public TabHeader(String title, Runnable onClose) {
		super(new BorderLayout());
		titleLabel.setText(title);
		final JButton closeButton = new JButton("×");
		
		this.add(titleLabel, BorderLayout.CENTER);
		this.add(closeButton, BorderLayout.EAST);
		
		closeButton.addActionListener(e -> {
			onClose.run();
		});
	}
	
	public void setTitle(String title) {
		this.titleLabel.setText(title);
	}
}
