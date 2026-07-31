package com.ys.vendingif.constant

class YsResult {
    internal interface ShipStatus {  //出货结果
        companion object {
            val SHIP_STATUS_SHIPING          = 1  //出货中
            val SHIP_STATUS_SUCCESS          = 2   //出货成功
            val SHIP_STATUS_FAIL             = 3  //出货失败
        }
        //省略部分代码....
    }
    // 其他业务模块常量管理


    internal interface DoResult {  //执行结果
        companion object {
            val DO_RESULT_NONE          = -1
            val DO_RESULT_DO_START            = 1   //开始执行
            val DO_RESULT_DOING            = 2   //执行中
            val DO_RESULT_SUCCESS          = 3   //执行成功（不是最终的结果判定）
            val DO_RESULT_FAIL             = 4  //执行失败
        }
        //省略部分代码....
    }

    internal interface DoorSatus {  //执行结果
        companion object {
            val DOOR_STATUS_NONE          = -1
            val DOOR_STATUS_CLOSE          = 0
            val DOOR_STATUS_OPEN           = 1
        }
        //省略部分代码....
    }
}