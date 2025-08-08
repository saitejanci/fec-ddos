package DDOS;

import org.cloudbus.cloudsim.brokers.DatacenterBrokerSimple;
import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.cloudlets.CloudletSimple;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.datacenters.DatacenterSimple;
import org.cloudbus.cloudsim.hosts.Host;
import org.cloudbus.cloudsim.hosts.HostSimple;
import org.cloudbus.cloudsim.resources.Pe;
import org.cloudbus.cloudsim.resources.PeSimple;
import org.cloudbus.cloudsim.schedulers.cloudlet.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.schedulers.vm.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.vms.Vm;
import org.cloudbus.cloudsim.vms.VmSimple;

import java.util.*;

public class DdosSimulation {

    private static final int HOST_MIPS = 1000;
    private static final int VM_MIPS = 1000;
    private static final int VM_PES = 2;
    private static final int CLOUDLET_PES = 1;
    private static final double CLOUDLET_SIZE_KB = 500;

    public static void main(String[] args) {
        CloudSim simulation = new CloudSim();
        DatacenterBrokerSimple broker = new DatacenterBrokerSimple(simulation);
        Datacenter fogDC = createFogNode(simulation);
        Datacenter cloudDC = createCloudNode(simulation);

        List<Datacenter> fogList = new ArrayList<>();
        fogList.add(fogDC);
        ConfiguringNetwork.setup(simulation, fogList, cloudDC);

        List<Vm> vmList = new ArrayList<>();

        Vm fogVm = new VmSimple(VM_MIPS, VM_PES).setRam(6144).setBw(1500).setSize(10000);
        fogVm.setCloudletScheduler(new CloudletSchedulerTimeShared());
        vmList.add(fogVm);

        Vm cloudVm = new VmSimple(VM_MIPS * 2, VM_PES).setRam(16384).setBw(3000).setSize(20000);
        cloudVm.setCloudletScheduler(new CloudletSchedulerTimeShared());
        vmList.add(cloudVm);

        broker.submitVmList(vmList);

        Random latencyGen = new Random();
        Map<Cloudlet, Double> latencyMap = new HashMap<>();

        broker.setVmMapper(cloudlet -> {
            boolean isDdos = cloudlet.getLength() > 3000;
            if (isDdos) {
                double latency = 5 + (10 * latencyGen.nextDouble()); 
                latencyMap.put(cloudlet, latency);
                return fogVm;
            } else {
                double latency = 30 + (30 * latencyGen.nextDouble()); 
                latencyMap.put(cloudlet, latency);
                return cloudVm;
            }
        });

        List<Cloudlet> cloudlets = DdosInputSender.generateTraffic(10, CLOUDLET_PES);
        for (int i = 0; i < cloudlets.size(); i++) {
            cloudlets.get(i).setId(i);
        }

        broker.submitCloudletList(cloudlets);
        simulation.start();

        System.out.println("\n=== DDoS Detection Simulation Results ===");

        double totalEdgeFinish = 0, totalCloudFinish = 0;
        double totalEdgeLatency = 0, totalCloudLatency = 0;
        double totalEdgeData = 0, totalCloudData = 0;
        int edgeCount = 0, cloudCount = 0;

        for (Cloudlet cl : cloudlets) {
            Vm vm = cl.getVm();
            String type = cl.getLength() > 3000 ? "DDoS" : "NORMAL";
            String vmType;

            if (vm == fogVm) {
                vmType = "FOG";
                edgeCount++;
                totalEdgeFinish += cl.getFinishTime();
                totalEdgeLatency += latencyMap.getOrDefault(cl, 0.0);
                totalEdgeData += CLOUDLET_SIZE_KB;
            } else if (vm == cloudVm) {
                vmType = "CLOUD";
                cloudCount++;
                totalCloudFinish += cl.getFinishTime();
                totalCloudLatency += latencyMap.getOrDefault(cl, 0.0);
                totalCloudData += CLOUDLET_SIZE_KB;
            } else {
                vmType = "UNKNOWN";
            }

            System.out.printf("Cloudlet %d [%s] processed by VM %d (%s), Finish: %.2f sec, Latency: %.2f ms\n",
                    cl.getId(), type, vm.getId(), vmType, cl.getFinishTime(), latencyMap.getOrDefault(cl, 0.0));
        }

        System.out.println("\n=== Key Performance Metrics ===");

        System.out.printf("Average FOG Processing Time: %.2f sec\n", edgeCount == 0 ? 0 : totalEdgeFinish / edgeCount);
        System.out.printf("Average CLOUD Processing Time: %.2f sec\n", cloudCount == 0 ? 0 : totalCloudFinish / cloudCount);

        System.out.printf("Average FOG Latency: %.2f ms\n", edgeCount == 0 ? 0 : totalEdgeLatency / edgeCount);
        System.out.printf("Average CLOUD Latency: %.2f ms\n", cloudCount == 0 ? 0 : totalCloudLatency / cloudCount);

        double totalData = totalEdgeData + totalCloudData;
        System.out.printf("Data Processed at FOG: %.2f KB (%.2f%%)\n", totalEdgeData, (totalEdgeData / totalData) * 100);
        System.out.printf("Data Processed at CLOUD: %.2f KB (%.2f%%)\n", totalCloudData, (totalCloudData / totalData) * 100);
    }

    private static Datacenter createFogNode(CloudSim simulation) {
        List<Pe> peList = new ArrayList<>();
        peList.add(new PeSimple(HOST_MIPS));
        peList.add(new PeSimple(HOST_MIPS));

        List<Host> hostList = new ArrayList<>();
        Host host = new HostSimple(8192, 100000, 10000, peList);
        host.setVmScheduler(new VmSchedulerTimeShared());
        hostList.add(host);

        Datacenter dc = new DatacenterSimple(simulation, hostList);
        dc.getCharacteristics().setCostPerSecond(0.01).setCostPerBw(0.05);
        return dc;
    }

    private static Datacenter createCloudNode(CloudSim simulation) {
        List<Pe> peList = new ArrayList<>();
        peList.add(new PeSimple(HOST_MIPS * 2));
        peList.add(new PeSimple(HOST_MIPS * 2));

        List<Host> hostList = new ArrayList<>();
        Host host = new HostSimple(32768, 200000, 20000, peList);
        host.setVmScheduler(new VmSchedulerTimeShared());
        hostList.add(host);

        Datacenter dc = new DatacenterSimple(simulation, hostList);
        dc.getCharacteristics().setCostPerSecond(0.03).setCostPerBw(0.10);
        return dc;
    }
}
