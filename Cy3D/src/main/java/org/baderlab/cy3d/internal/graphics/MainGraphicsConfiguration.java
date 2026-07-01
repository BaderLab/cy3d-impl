package org.baderlab.cy3d.internal.graphics;

import javax.swing.JComponent;
import javax.swing.RootPaneContainer;

import org.baderlab.cy3d.internal.data.GraphicsData;
import org.baderlab.cy3d.internal.input.handler.InputEventListener;
import org.baderlab.cy3d.internal.input.handler.ToolPanel;

/**
 * An implementation for the {@link GraphicsConfiguration} interface to be used
 * for main rendering windows. That is, this handler fully supports keyboard
 * and mouse input, as well as selection and picking.
 * 
 */
public class MainGraphicsConfiguration extends AbstractGraphicsConfiguration {
	
//	private final ShapePickingProcessor shapePickingProcessor;
	
	private JComponent frame;
	private InputEventListener inputHandler;
	private ToolPanel toolPanel;
			
	
	public MainGraphicsConfiguration() {
//		shapePickingProcessor = new DefaultShapePickingProcessor(new RenderNodesProcedure(), new RenderArcEdgesProcedure());
//		
//		add(new ResetSceneProcedure());
//		add(new PositionCameraProcedure());
//		
//		add(new RenderNodesProcedure());
//		add(new RenderArcEdgesProcedure());
//		add(new RenderSelectionBoxProcedure());
//		add(new RenderNodeLabelsProcedure());
	}
	
	@Override
	public void initializeFrame(JComponent component, JComponent inputComponent) {
		this.frame = component;
		if(component instanceof RootPaneContainer) {
			this.toolPanel = new ToolPanel((RootPaneContainer)component, inputComponent);
		}
	}
	
	
	@Override
	public void initialize(GraphicsData graphicsData) {
//		super.initialize(graphicsData);
//		shapePickingProcessor.initialize(graphicsData);
//		
//		// Input handler
//		MouseZoneInputListener mouseZoneListener = MouseZoneInputListener.attach(frame, graphicsData.getInputComponent(), graphicsData);
//		inputHandler = MainInputEventListener.attach(graphicsData.getInputComponent(), graphicsData, mouseZoneListener);
//		
//		// EventBus
//		EventBus eventBus = graphicsData.getEventBus();
//		if(toolPanel != null) {
//			toolPanel.setEventBus(eventBus);
//		}
//		MainEventBusListener eventBusListener = new MainEventBusListener(graphicsData);
//		eventBus.register(eventBusListener);
//		eventBus.register(mouseZoneListener);
//		
//		// Manually fit the network into the view for the first frame
//		Collection<? extends View<CyNode>> nodeViews = graphicsData.getNetworkSnapshot().getNodeViews(); 
//		eventBusListener.handleFitInViewEvent(new FitInViewEvent(nodeViews));
	}
	
//	private void updateCameraOrigin() {
//		double x = getCameraValue(Cy3DVisualLexicon.NETWORK_CAMERA_ORIGIN_X);
//		double y = getCameraValue(Cy3DVisualLexicon.NETWORK_CAMERA_ORIGIN_Y);
//		double z = getCameraValue(Cy3DVisualLexicon.NETWORK_CAMERA_ORIGIN_Z);
//		Vector3 vpOrigin = new Vector3(x,y,z);
//		
//		OriginOrbitCamera camera = graphicsData.getCamera();
//		if(!camera.getTarget().equals(vpOrigin)) {
//			camera.setTarget(vpOrigin);
//		}
//	}
	
//	private double getCameraValue(VisualProperty<Double> vp) {
//		Double x = graphicsData.getNetworkSnapshot().getVisualProperty(vp);
//		return x == null ? 0.0 : x;
//	}
	
	@Override
	public void update() {
//		updateCameraOrigin();
//		shapePickingProcessor.processPicking(graphicsData);
	}

	
	@Override
	public void dispose() {
		inputHandler.dispose();
	}
	

	@Override
	public String toString() {
		return "MainGraphicsConfiguration";
	}

}