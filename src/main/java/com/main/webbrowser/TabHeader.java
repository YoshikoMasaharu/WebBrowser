package com.main.webbrowser;

import java.io.Serial;
import java.awt.BorderLayout;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;

// タブに関するクラス
public class TabHeader extends JPanel {
	@Serial
	static final long serialVersionUID = 1L;
	
	private final JLabel titleLabel = new JLabel();
	
	public TabHeader(String title, Runnable onClose) {
		super(new BorderLayout());
		titleLabel.setText(title);
		final JButton closeButton = new JButton("×");
		
		closeButton.setBorderPainted(false);
		closeButton.setContentAreaFilled(false);
		closeButton.setFocusable(false);
		closeButton.setMargin(new Insets(0, 2, 0, 2));
		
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
