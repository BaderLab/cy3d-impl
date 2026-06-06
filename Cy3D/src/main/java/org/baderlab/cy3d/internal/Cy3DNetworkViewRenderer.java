package org.baderlab.cy3d.internal;

import org.cytoscape.application.NetworkViewRenderer;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.view.model.CyNetworkViewFactory;
import org.cytoscape.view.presentation.RenderingEngineFactory;

/**
 * This is the main service that is registered with Cytoscape.
 * @author mkucera
 */
public class Cy3DNetworkViewRenderer implements NetworkViewRenderer {

	public static final String ID = "org.baderlab.cy3d";
	public static final String DISPLAY_NAME = "Cy3D";
	
	private final CyNetworkViewFactory networkViewFactory;
	private final RenderingEngineFactory<CyNetwork> mainFactory;
	private final RenderingEngineFactory<CyNetwork> birdsEyeFactory;
	
	public Cy3DNetworkViewRenderer(CyNetworkViewFactory networkViewFactory, 
			                       RenderingEngineFactory<CyNetwork> mainFactory, 
			                       RenderingEngineFactory<CyNetwork> birdsEyeFactory) {
		
		this.networkViewFactory = networkViewFactory;
		this.mainFactory = mainFactory;
		this.birdsEyeFactory = birdsEyeFactory;
	}
	
	
	@Override
	public String getId() {
		return ID;
	}

	@Override
	public CyNetworkViewFactory getNetworkViewFactory() {
		return networkViewFactory;
	}

	@Override
	public RenderingEngineFactory<CyNetwork> getRenderingEngineFactory(String context) {
		return switch(context) {
			case DEFAULT_CONTEXT -> mainFactory;
			case BIRDS_EYE_CONTEXT -> birdsEyeFactory;
			default -> null;
		};
	}

	@Override
	public String toString() {
		return DISPLAY_NAME;
	}
}
