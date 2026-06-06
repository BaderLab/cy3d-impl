package org.baderlab.cy3d.internal.event;

import java.util.Collection;

import org.baderlab.cy3d.internal.camera.CameraPosition;
import org.baderlab.cy3d.internal.input.handler.MouseMode;
import org.cytoscape.model.CyNode;
import org.cytoscape.view.model.View;

public class Events {
	
	private Events() {}
	
	public record BirdsEyeCameraChangeEvent(CameraPosition newCameraPosition) {}
	
	public record BoundingBoxUpdateEvent(CameraPosition cameraPosition) {}
	
	public record FitInViewEvent(Collection<? extends View<CyNode>> selectedNodeViews) {}
	
	public record MainCameraChangeEvent(CameraPosition newCameraPosition) {}
	
	public record MouseModeChangeEvent(MouseMode mouseMode) {}
	
	public record ShowLabelsEvent(boolean showLabels) {}
	
	public record UpdateNetworkViewEvent() {}
	
}
