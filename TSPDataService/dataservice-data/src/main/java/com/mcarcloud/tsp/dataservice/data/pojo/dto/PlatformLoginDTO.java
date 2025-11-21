package com.mcarcloud.tsp.dataservice.data.pojo.dto;

import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.PlatformLoginDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

@Data
@NoArgsConstructor
public class PlatformLoginDTO extends PlatformLoginDO {
    /**
     * (8-19)平台登入用户名
     */
//    @Value("${platform.username}")
    private String username;

    /**
     * (20-39)平台登入密码
     */
//    @Value("${platform.password}")
    private String password;

    public PlatformLoginDTO(LocalDateTime loginTime, Integer sequenceNumber, Integer encryptionMethod, String username, String password) {
        this.loginTime = loginTime;
        this.sequenceNumber = sequenceNumber;
        this.encryptionMethod = encryptionMethod;
        this.username = username;
        this.password = password;
    }

    @Nullable
    public byte[] toData() {
        try {
            List<Byte> dataList = new LinkedList<>();

            byte[] time = DataUtil.dateToBytes(loginTime);
            for (byte b : time) {
                dataList.add(b);
            }

            dataList.add((byte) ((sequenceNumber >> 8) & 0xff));  //TODO: test
            dataList.add((byte) (sequenceNumber & 0xff));

            byte[] usernameBytes = username.getBytes();
            for (int i = 0; i < 12; i++) {
                if (i < usernameBytes.length) {
                    dataList.add(usernameBytes[i]);
                } else {
                    dataList.add((byte) 0x00);
                }
            }

            byte[] passwordBytes = password.getBytes();
            for (int i = 0; i < 20; i++) {
                if (i < passwordBytes.length) {
                    dataList.add(passwordBytes[i]);
                } else {
                    dataList.add((byte) 0x00);
                }
            }

            dataList.add(encryptionMethod.byteValue());  //TODO: test

            return DataUtil.toPrimitive(dataList);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
