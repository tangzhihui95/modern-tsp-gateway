package com.mcarcloud.tsp.dataservice.forward;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.pojo.VehicleAlert;
import com.mcarcloud.tsp.dataservice.data.pojo.VehicleIntegrate;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class VehicleComplianceTesting {
    public static final String[] TESTING_ITEM_NAMES = {"无效", "登入登出测试", "报警测试", "补发测试", "行驶测试", "充电测试"};

    public static final String RESULT_MSG_NOT_SUPPORT_TESTING_ITEM = "不支持的测试项目";
    public static final String RESULT_MSG_NOT_RECEIVE_ALL_NEED_PAYLOAD = "未收到所有所需数据";
    public static final String RESULT_MSG_RECEIVE_NOT_SUPPORT_PAYLOAD = "收到无法解析的数据";
    public static final String RESULT_MSG_RECEIVE_ERR_PAYLOAD = "收到非该测试项目数据";
    public static final String RESULT_MSG_SUCCESS = "通过";

    private TestingSubItem[][] testingItemsArr = {
            {new VehicleLoginTestingSubItem(),  //0
                    new VehicleRealtimeDataTestingSubItem(TestingSubItem.ANY),
                    new VehicleLogoutTestingSubItem()},
            {new VehicleLoginTestingSubItem(),  //1:登入登出测试
                    new VehicleRealtimeDataTestingSubItem(TestingSubItem.ANY),
                    new VehicleLogoutTestingSubItem()},
            {new VehicleLoginTestingSubItem(),  //2:报警测试
                    new VehicleAlertDataTestingSubItem(TestingSubItem.ANY),
                    new VehicleLogoutTestingSubItem()},
            {new VehicleLoginTestingSubItem(),   //3.补发测试
                    new VehicleRealtimeDataTestingSubItem(1),
                    new VehicleHistoricalDataTestingSubItem(1),
                    new VehicleRealtimeDataTestingSubItem(1),
                    new VehicleLogoutTestingSubItem()},
            {new VehicleLoginTestingSubItem(),   //4.行驶测试
                    new VehicleRealtimeDataTestingSubItem(1),
                    new VehicleRunDataTestingSubItem(1),
                    new VehicleRealtimeDataTestingSubItem(1),
                    new VehicleLogoutTestingSubItem()},
            {new VehicleLoginTestingSubItem(),   //5.充电测试
                    new VehicleRealtimeDataTestingSubItem(1),
                    new VehicleChargingDataTestingSubItem(1),
                    new VehicleRealtimeDataTestingSubItem(1),
                    new VehicleLogoutTestingSubItem()}
    };

    /**
     * 测试结果
     */
    @Data
    public static class VehicleComplianceTestingResult {
        boolean isFinished;  //测试是否结束
        boolean success;  //是否成功
        String msg;  //错误原因
        List<String> payloadList;

        public VehicleComplianceTestingResult() {
            this.isFinished = false;
            this.success = false;
            this.msg = RESULT_MSG_NOT_RECEIVE_ALL_NEED_PAYLOAD;
            this.payloadList = new ArrayList<>();
        }

        public void addPayload(byte[] payload) {
            if (payloadList.size() > 100) {
                payloadList.remove(0);
            }

            payloadList.add(DataUtil.toHexString(payload));
        }

        public void finish(boolean success, String msg) {
            setFinished(true);
            setSuccess(success);
            setMsg(msg);
        }
    }

    private final int testingItemIndex;  //测试项目序号
    private final String vin;
    private VehicleComplianceTestingResult result;

    public VehicleComplianceTestingResult getResult() {
        return result;
    }

    public int getTestingItemIndex() {
        return testingItemIndex;
    }

    public String getVin() {
        return vin;
    }

    public VehicleComplianceTesting(int testingItemIndex, String vin) {
        this.testingItemIndex = testingItemIndex;
        this.vin = vin;
        this.result = new VehicleComplianceTestingResult();

        if (testingItemIndex >= testingItemsArr.length) {
            this.result.finish(false, RESULT_MSG_NOT_SUPPORT_TESTING_ITEM);
        }
    }

    public boolean receiveVehicleData(byte[] payload) {
        if (isFinished()) {
            //测试已结束
            return false;
        }

        //1.解析数据
        DataPacket dataPacket = DataPacket.create(payload, false);
        if (dataPacket == null) {
            //数据错误，结束测试
            result.finish(false, RESULT_MSG_RECEIVE_NOT_SUPPORT_PAYLOAD);
            return false;
        } else {
            String vin = dataPacket.getVin();

            if (!StringUtils.equals(vin, this.vin)) {
                //非测试车数据
                return false;
            }


            //处理测试数据
            if (handleTestingData(dataPacket)) {
                result.addPayload(payload);
                return true;
            } else {
                return false;
            }
        }
    }

    private void sendACKToVehicle() {

    }

    private boolean handleTestingData(DataPacket dataPacket) {
        TestingSubItem[] testingItems = testingItemsArr[testingItemIndex];

        boolean res;
        for (int i = 0; i < testingItems.length; i++) {
            TestingSubItem subItem = testingItems[i];
            if (subItem.isFinished()) {
                continue;  //该测试子项目已完成，进行下一项
            }

            res = subItem.receiveVehicleData(dataPacket);
            if (subItem.isFinished()) {
                //收到这帧数据后，该测试子项目完成
                if (subItem.isSuccess()) {
                    //该测试子项目通过
                    if (i == testingItems.length - 1) {
                        //全部子项目已通过
                        result.finish(true, RESULT_MSG_SUCCESS);
                        return true;
                    } else {
                        //empty(还有子项目未进行)
                    }
                } else {
                    //该测试子项目未通过
                    result.finish(false, RESULT_MSG_RECEIVE_ERR_PAYLOAD);
                    return false;
                }
            } else {
                //empty(收到这帧数据后，该测试子项目未完成，继续接收数据)
            }

            if (res == false) {
                //该子测试项目已处理该数据且该数据应传递给下一个测试子项目
                continue;
            }
            return true;
        }

        return false;
    }

    @Data
    public static class TestingSubItem {
        public static final int ANY = -1;

        protected int dataType;
        protected int num;  //为-1时表示接收该类型数据数量无限制

        protected boolean isFinished = false;  //是否完成该项测试
        protected boolean success = false;
        protected int receiveDataNum = 0;

        /**
         * 返回true表示该子项目已处理该数据，false表示已处理该数据且该数据应传递给下一个测试子项目
         *
         * @param dataPacket
         * @return
         */
        public boolean receiveVehicleData(DataPacket dataPacket) {
            if (isFinished || num <= 0 || receiveDataNum > num) {
                throw new IllegalArgumentException();
            }

            if (dataType == dataPacket.getDataType()) {
                receiveDataNum++;

                if (num == receiveDataNum) {
                    setResult(true);
                }
            } else {
                setResult(false);
            }

            return true;
        }

        protected void setResult(boolean success) {
            this.success = success;
            this.isFinished = true;
        }
    }

    public static class VehicleLoginTestingSubItem extends TestingSubItem {
        public VehicleLoginTestingSubItem() {
            this.dataType = DataTypeEnum.LOGIN;
            this.num = 1;
        }
    }

    public static class VehicleLogoutTestingSubItem extends TestingSubItem {
        public VehicleLogoutTestingSubItem() {
            this.dataType = DataTypeEnum.LOGOUT;
            this.num = 1;
        }
    }

    public static class VehicleRealtimeDataTestingSubItem extends TestingSubItem {
        public VehicleRealtimeDataTestingSubItem(int num) {
            this.dataType = DataTypeEnum.REAL_TIME_DATA;
            this.num = num;
        }

        @Override
        public boolean receiveVehicleData(DataPacket dataPacket) {
            if (isFinished) {
                throw new IllegalArgumentException();
            }

            if (dataType == dataPacket.getDataType()) {
                receiveDataNum++;

                return true;
            } else {
                if (receiveDataNum >= num) {
                    setResult(true);
                } else {
                    setResult(false);
                }
                return false;
            }
        }
    }

    public static class VehicleHistoricalDataTestingSubItem extends VehicleRealtimeDataTestingSubItem {
        public VehicleHistoricalDataTestingSubItem(int num) {
            super(num);
            this.dataType = DataTypeEnum.HISTORICAL_DATA;
            this.num = num;
        }
    }

    public static class VehicleAlertDataTestingSubItem extends TestingSubItem {
        public VehicleAlertDataTestingSubItem(int num) {
            this.dataType = DataTypeEnum.REAL_TIME_DATA;
            this.num = num;
        }

        @Override
        public boolean receiveVehicleData(DataPacket dataPacket) {
            if (isFinished) {
                throw new IllegalArgumentException();
            }

            if (dataType == dataPacket.getDataType()) {
                receiveDataNum++;

                List<Object> dataObjectList = (List<Object>) dataPacket.parseToObject();
                for (Object o : dataObjectList) {
                    if (o instanceof VehicleAlert) {
                        VehicleAlert vehicleAlert = (VehicleAlert) o;
                        if (vehicleAlert.getMaxAlarmLevel() > 0 && vehicleAlert.getGeneralAlarmSign() > 0) {
                            if (receiveDataNum >= num) {
                                success = true;
                            }
                        }
                    }
                }
                return true;
            } else {
                isFinished = true;
                return false;
            }
        }
    }

    public static class VehicleRunDataTestingSubItem extends TestingSubItem {
        public VehicleRunDataTestingSubItem(int num) {
            this.dataType = DataTypeEnum.REAL_TIME_DATA;
            this.num = num;
        }

        @Override
        public boolean receiveVehicleData(DataPacket dataPacket) {
            if (isFinished) {
                throw new IllegalArgumentException();
            }

            if (dataType == dataPacket.getDataType()) {
                receiveDataNum++;

                List<Object> dataObjectList = (List<Object>) dataPacket.parseToObject();
                for (Object o : dataObjectList) {
                    if (o instanceof VehicleIntegrate) {
                        VehicleIntegrate vehicleIntegrate = (VehicleIntegrate) o;
                        if (vehicleIntegrate.getSpeed() > 1) {
                            if (receiveDataNum >= num) {
                                success = true;
                            }
                        }
                    }
                }
                return true;
            } else {
                isFinished = true;
                return false;
            }
        }
    }

    public static class VehicleChargingDataTestingSubItem extends TestingSubItem {
        public VehicleChargingDataTestingSubItem(int num) {
            this.dataType = DataTypeEnum.REAL_TIME_DATA;
            this.num = num;
        }

        @Override
        public boolean receiveVehicleData(DataPacket dataPacket) {
            if (isFinished) {
                throw new IllegalArgumentException();
            }

            if (dataType == dataPacket.getDataType()) {
                receiveDataNum++;

                List<Object> dataObjectList = (List<Object>) dataPacket.parseToObject();
                for (Object o : dataObjectList) {
                    if (o instanceof VehicleIntegrate) {
                        VehicleIntegrate vehicleIntegrate = (VehicleIntegrate) o;
                        if (vehicleIntegrate.getChargeState() == 0x01
                                || vehicleIntegrate.getChargeState() == 0x02
                                || vehicleIntegrate.getChargeState() == 0x04 ) {
                            if (receiveDataNum >= num) {
                                success = true;
                            }
                        }
                    }
                }
                return true;
            } else {
                isFinished = true;
                return false;
            }
        }
    }

    private boolean isFinished() {
        return result.isFinished();
    }
}
