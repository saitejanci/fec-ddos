package DDOS;

import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.cloudlets.CloudletSimple;
import org.cloudbus.cloudsim.utilizationmodels.UtilizationModelDynamic;

import java.util.ArrayList;
import java.util.List;

public class DdosInputSender {

    public static List<Cloudlet> generateTraffic(int total, int pes) {
        List<Cloudlet> list = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            boolean isDdos = (i % 4 == 0); 
            int length = isDdos ? 4000 : 1000;
            Cloudlet cl = new CloudletSimple(length, pes);
            cl.setUtilizationModel(new UtilizationModelDynamic(0.8));
            list.add(cl);
        }
        return list;
    }
}
