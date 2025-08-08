package DDOS;

import org.cloudbus.cloudsim.brokers.DatacenterBrokerSimple;
import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.vms.Vm;

import java.util.List;

public class DdosDetector {

    public static void assignToVMs(List<Cloudlet> cloudlets, DatacenterBrokerSimple broker, Vm fogVm, Vm cloudVm) {
        for (Cloudlet cl : cloudlets) {
            if (cl.getLength() > 3000) {
                broker.bindCloudletToVm(cl, fogVm);  
            } else {
                broker.bindCloudletToVm(cl, cloudVm); 
            }
        }
    }
}
