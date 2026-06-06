package org.baderlab.cy3d.internal.event;

import java.util.Map;
import java.util.WeakHashMap;

import org.cytoscape.view.model.CyNetworkView;

import com.google.common.eventbus.EventBus;


/**
 * Acts as a single point for accessing the event bus for a Cy3DNetworkView.
 * 
 * @author mkucera
 */
public class EventBusProvider {

	private Map<CyNetworkView,EventBus> eventBusMap = new WeakHashMap<>();
	
	/**
	 * Returns an event bus that can be used by all the parts of the renderer
	 * for a particular 3D network view.
	 * @throws NullPointerException if netView is null
	 */
	public synchronized EventBus getEventBus(CyNetworkView netView) {
		Long suid = netView.getSUID();
		return eventBusMap.computeIfAbsent(netView, (t) -> new EventBus(suid.toString()));
	}
	
}
