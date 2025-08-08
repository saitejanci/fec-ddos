package DDOS;

import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.network.topologies.BriteNetworkTopology;
import org.cloudbus.cloudsim.network.topologies.NetworkTopology;

import java.util.List;

public class ConfiguringNetwork {

    public static void setup(CloudSim simulation, List<Datacenter> fogNodes, Datacenter cloudDC) {
        NetworkTopology topology = new BriteNetworkTopology();
        simulation.setNetworkTopology(topology);

        int fogId = (int) fogNodes.get(0).getId();
        int cloudId = (int) cloudDC.getId();

        topology.addLink(fogId, cloudId, 10000.0, 30.0);
    }
}
