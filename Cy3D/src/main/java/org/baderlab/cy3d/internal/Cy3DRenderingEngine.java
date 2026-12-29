package org.baderlab.cy3d.internal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.lang.reflect.InvocationTargetException;
import java.util.Properties;
import java.util.concurrent.ScheduledExecutorService;

import javax.swing.*;

import org.baderlab.cy3d.internal.event.EventBusProvider;
import org.baderlab.cy3d.internal.graphics.GraphicsConfiguration;
import org.baderlab.cy3d.internal.opengl.GLOffscreenPanel;
import org.baderlab.cy3d.internal.opengl.TriangleRenderer;
import org.baderlab.cy3d.internal.task.TaskFactoryListener;
import org.cytoscape.ding.icon.VisualPropertyIconFactory;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.view.model.CyNetworkView;
import org.cytoscape.view.model.View;
import org.cytoscape.view.model.VisualLexicon;
import org.cytoscape.view.model.VisualProperty;
import org.cytoscape.view.presentation.RenderingEngine;
import org.cytoscape.work.swing.DialogTaskManager;

/** 
 * This class represents a Cy3DRenderingEngine, responsible for
 * creating a rendering of a {@link CyNetwork}.
 */
class Cy3DRenderingEngine implements RenderingEngine<CyNetwork> {
	
	private final CyNetworkView networkView;
	private final VisualLexicon visualLexicon;
	
	private GLOffscreenPanel panel;
	private Properties props;
	
	private ScheduledExecutorService scheduler;
	
	
	public Cy3DRenderingEngine(
			JComponent component,
			JComponent inputComponent,
			CyNetworkView viewModel, 
			VisualLexicon visualLexicon, 
			EventBusProvider eventBusProvider, 
			GraphicsConfiguration configuration,
			TaskFactoryListener taskFactoryListener, 
			DialogTaskManager taskManager) {
		
		this.networkView = viewModel;
		this.visualLexicon = visualLexicon;
		this.props = new Properties();
		
		setUpCanvas(component, inputComponent, configuration, eventBusProvider, taskFactoryListener, taskManager);
	}
	
	
	/** Set up the canvas by creating and placing it, along with a Graphics
	 * object, into the container
	 * 
	 * @param container A container in the GUI window used to contain
	 * the rendered results
	 */
	private void setUpCanvas(JComponent container, JComponent inputComponent, 
			                 GraphicsConfiguration configuration, EventBusProvider eventBusProvider, 
			                 TaskFactoryListener taskFactoryListener, DialogTaskManager taskManager) {
		
		// This must be a lightweight component. A heavyweight canvas like AWTGLCanvas doesn't work inside Cytoscape,
		// see GLOffscreenPanel for the reasons.
		panel = new GLOffscreenPanel(new TriangleRenderer());
		layoutPanel(container, panel);
		
		
//		GLProfile profile = GLProfile.getDefault(); // Use the system's default version of OpenGL
//		GLCapabilities capabilities = new GLCapabilities(profile);
//		capabilities.setHardwareAccelerated(true);
//		capabilities.setDoubleBuffered(true);
//		
//		panel = new GLJPanel(capabilities); // GLJPanel is meant to be used with JInternalFrame
//		panel.setIgnoreRepaint(true); // TODO: check if negative effects produced by this
//		//panel.setDoubleBuffered(true);
		
//		EventBus eventBus = eventBusProvider.getEventBus(networkView);
//
//		GraphicsData graphicsData = new GraphicsData(visualLexicon, eventBus, panel, inputComponent);
//		graphicsData.setTaskFactoryListener(taskFactoryListener);
//		graphicsData.setTaskManager(taskManager);
//		
//		var renderEventListener = new RenderEventListener(networkView, configuration, graphicsData);
//		panel.addGLEventListener(renderEventListener);
		

//		configuration.initializeFrame(container, inputComponent);
//		
		// Check if the view model has changed approximately 60 times per second
//		scheduler = Executors.newScheduledThreadPool(1);
//		scheduler.scheduleAtFixedRate(() -> {
//			if(networkView.dirty(true)) {
//				panel.repaint();
//			}
//		}, 0, 20, TimeUnit.MILLISECONDS);
		
//		
//		// Also update the panel if the renderer's internal state changes, eg on mouse input
//		eventBus.register(new Object() {
//			@Subscribe
//			public void handleUpdateNetworkViewEvent(UpdateNetworkViewEvent e) {
//				panel.repaint();
//			}
//		});
//		
//		var networkViewListener = new Cy3DNetworkViewListener(graphicsData, networkView);
//		networkView.addNetworkViewListener(networkViewListener);
	}
	
	private static void layoutPanel(JComponent container, JPanel panel) {
		if (container instanceof RootPaneContainer rootPaneContainer) {
			var pane = rootPaneContainer.getContentPane();
			pane.setLayout(new BorderLayout());
			pane.add(panel, BorderLayout.CENTER);
		} else {
			container.setLayout(new BorderLayout());
			container.add(panel, BorderLayout.CENTER);
		}
	}
	
	@Override
	public View<CyNetwork> getViewModel() {
		return networkView;
	}

	@Override
	public VisualLexicon getVisualLexicon() {
		return visualLexicon;
	}

	@Override
	public Properties getProperties() {
		return props; // can't return null or (File > Print) won't work
	}
	
	@Override
	public Printable createPrintable() {
		return null;
	}

	@Override
	public Image createImage(int width, int height) {
		Image image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
		runOffscreen(() -> {
			Dimension panelSize = panel.getSize();
			Graphics g = image.getGraphics();
			
			panel.setSize(width, height);
			panel.paint(g);
			panel.setSize(panelSize);
			
			g.dispose();
		});
		return image;
	}

	@Override
	public <V> Icon createIcon(VisualProperty<V> vp, V value, int w, int h) {
		return VisualPropertyIconFactory.createIcon(value, w, h);
	}

	@Override
	public void printCanvas(final Graphics printCanvas) {
		runOffscreen(() -> panel.print(printCanvas));
	}
	
	/** 
	 * Cytoscape may export images from a task thread, but the panel's OpenGL context may only be used on the EDT.
	 */
	private void runOffscreen(Runnable painter) {
		Runnable task = () -> {
			painter.run();
			if(!panel.isDisplayable()) {
				panel.releaseGL(); // not in a window, so nothing else would free these resources
			}
		};
		
		if(SwingUtilities.isEventDispatchThread()) {
			task.run();
			return;
		}
		try {
			SwingUtilities.invokeAndWait(task);
		} catch(InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch(InvocationTargetException e) {
			throw new RuntimeException(e.getCause());
		}
	}
	
	@Override
	public String getRendererId() {
		return Cy3DNetworkViewRenderer.ID;
	}
	
	@Override
	public void dispose() {
		System.out.println("Cy3DRenderingEngine.dispose()");
		if(scheduler != null) { // not started yet, see setUpCanvas()
			scheduler.shutdownNow();
		}
		if(SwingUtilities.isEventDispatchThread()) {
			panel.releaseGL();
		} else {
			SwingUtilities.invokeLater(panel::releaseGL);
		}
	}
}
