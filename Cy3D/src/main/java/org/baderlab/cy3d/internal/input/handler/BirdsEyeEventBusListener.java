package org.baderlab.cy3d.internal.input.handler;

/**
 * Updates the birds-eye camera whenever the main camera changes 
 * by listening for camera change events on the event bus.
 * 
 * @author mkucera
 */
public class BirdsEyeEventBusListener {
	
	// The GraphicsData from the birds-eye renderer.
//	private final GraphicsData graphicsData;
//	private final RenderBoundingBoxProcedure boundingBoxProc;
//	
//	
//	public BirdsEyeEventBusListener(GraphicsData graphicsData, RenderBoundingBoxProcedure boundingBoxProc) {
//		this.graphicsData = graphicsData;
//		this.boundingBoxProc = boundingBoxProc;
//	}
//	
//	@Subscribe
//	public void handleFitInViewEvent(FitInViewEvent e) {
//		Camera camera = graphicsData.getCamera();
//		// ignore selected node views, always use all of them
//		Collection<? extends View<CyNode>> nodeViews = graphicsData.getNetworkSnapshot().getNodeViews(); 
//		NetworkToolkit.fitInView(camera, nodeViews, GraphicsData.DISTANCE_SCALE, 3.0, 5.0);
//	}
//	
//	@Subscribe
//	public void handleMainCameraChangeEvent(MainCameraChangeEvent e) {
//		var mainCamera = e.newCameraPosition();
//		OriginOrbitCamera birdsEyeCamera = graphicsData.getCamera();
//		
//		// maintain constant distance, originally set by the FitInViewEvent
//		double distance = birdsEyeCamera.getDistance();
//		birdsEyeCamera.moveTo(mainCamera.getPosition(), mainCamera.getUp());
//		birdsEyeCamera.setDistance(distance);
//	}
//	
//	@Subscribe
//	public void handleBoundingBoxUpdateEvent(BoundingBoxUpdateEvent e) {
//		boundingBoxProc.updateBounds(e.cameraPosition());
//	}
	
}
