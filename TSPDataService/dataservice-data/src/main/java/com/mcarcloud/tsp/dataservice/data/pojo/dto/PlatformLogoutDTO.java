package com.mcarcloud.tsp.dataservice.data.pojo.dto;

import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.PlatformLogoutDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

@Data
@NoArgsConstructor
public class PlatformLogoutDTO extends PlatformLogoutDO {

    public PlatformLogoutDTO(LocalDateTime logoutTime, Integer sequenceNumber) {
        this.logoutTime = logoutTime;
        this.sequenceNumber = sequenceNumber;
    }

    @Nullable
    public byte[] toData() {
        try {
            List<Byte> dataList = new LinkedList<>();

            byte[] time = DataUtil.dateToBytes(logoutTime);
            for (byte b : time) {
                dataList.add(b);
            }

            dataList.add((byte) ((sequenceNumber >> 8) & 0xff));  //TODO: test
            dataList.add((byte) (sequenceNumber & 0xff));

            return DataUtil.toPrimitive(dataList);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
