package org.baderlab.cy3d.internal;

import java.awt.Insets;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import javax.swing.text.html.HTMLEditorKit;

import org.cytoscape.application.swing.CySwingApplication;
import org.cytoscape.util.swing.OpenBrowser;


@SuppressWarnings("serial")
public class AboutDialog extends JDialog {

	private static final String BUILD_PROPS_FILE = "/buildinfo.props";
	private static final String BUILD_VERSION = "build.version";
	private static final String BUILD_TIMESTAMP = "build.timestamp";
	
	private final OpenBrowser openBrowser;

	
	public AboutDialog(CySwingApplication application, OpenBrowser openBrowser) {
		super(application.getJFrame(), "About Cy3D", ModalityType.MODELESS);
		this.openBrowser = openBrowser;
		
		setResizable(false);

		var buildProps = getBuildProperties();
		String version = buildProps.getProperty(BUILD_VERSION);
		String timestamp = buildProps.getProperty(BUILD_TIMESTAMP);
		
		// main panel for dialog box
		var editorPane = new JEditorPane();
		editorPane.setMargin(new Insets(10, 10, 10, 10));
		editorPane.setEditable(false);
		editorPane.setEditorKit(new HTMLEditorKit());
		editorPane.addHyperlinkListener(new HyperlinkAction(editorPane));

		editorPane.setText(
			"""
			<html>
				<body>
				<table border='0'>
				<tr>
					<td width='125'></td>
					<td width='200'>
						<p align=center><b>Cy3D</b><BR>A Cytoscape App<BR><BR></p>
						<p align=center>Version: %s<br>Build: %s</p>
					</td>
					<td width='125'><div align='right'></td>
				</tr>
				</table>
				<p align=center>
					3D Network Renderer for Cytoscape.<BR><BR>
					by Mike Kucera, Yue Dong and Gary Bader<BR>
					<a href='https://baderlab.org/'>Bader Lab</a>, University of Toronto<BR><BR>
					Docs: <a href='https://cy3d.readthedocs.io'>cy3d.readthedocs.io</a>
				</p>
				</body>
			</html>
			""".formatted(version, timestamp));
		
		setContentPane(editorPane);
	}
	
	
	private Properties getBuildProperties() {
		InputStream in = CyActivator.class.getResourceAsStream(BUILD_PROPS_FILE);
		if(in == null)
			return new Properties();
		
		try (in) {
			var buildProps = new Properties();
			buildProps.load(in);
			return buildProps;
		} catch(IOException e) {
			return new Properties();
		}
	}

	private class HyperlinkAction implements HyperlinkListener {
		@SuppressWarnings("unused")
		JEditorPane pane;

		public HyperlinkAction(JEditorPane pane) {
			this.pane = pane;
		}

		public void hyperlinkUpdate(HyperlinkEvent event) {
			if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
				openBrowser.openURL(event.getURL().toString());
			}
		}
	}
}
