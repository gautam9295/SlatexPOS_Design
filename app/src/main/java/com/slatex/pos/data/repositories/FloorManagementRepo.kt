package com.slatex.pos.data.repositories

import androidx.room.Transaction
import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.data.local.room.dao.FloorDao
import com.slatex.pos.data.local.room.dao.TableDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.FloorList
import com.slatex.pos.domain.dto.response.sync.TableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FloorManagementRepo @Inject constructor(
    private val floorDao: FloorDao,
    private  val canvasItemDao: CanvasItemDao,
    private  val tableDao: TableDao,
    private val apiService: ApiService
) {
    fun getAllFloorFlowList(): Flow<List<FloorList>> {
        return floorDao.getFloor()
    }

     fun getAllFloorHomeFlowList(): Flow<List<FloorList>> {
         return floorDao.getFloorHome()
    }

     fun getAllTable():  Flow<List<TableList>> {
        return  tableDao.getAllTable()
    }


    fun getAllCanvasFlowList(): Flow<List<CanvasItem>> {
        return canvasItemDao.getAllCanvasFlowList()
    }
    fun insertCanvasItem(item: List<CanvasItem>) {
        canvasItemDao.insertItem(item)
    }

    fun updateCanvasItem(item: CanvasItem) {
        canvasItemDao.updateItem(item)
    }
    @Transaction
    suspend fun replaceCanvasForFloor(
        floorId: Int,
        items: List<CanvasItem>
    ) {
        canvasItemDao.clearAllItems(floorId)
        canvasItemDao.insertItem(items)
    }


    suspend fun clearAllCanvasItem(floorId: Int) {
        return withContext(Dispatchers.IO) {
            canvasItemDao.clearAllItems(floorId)
            floorDao.updateFloorLayoutJsonByCleanId(floorId)
        }
    }

    suspend fun clearItem(floorId: Int, tableId: Int) {
        return withContext(Dispatchers.IO) {
            canvasItemDao.clearItem(floorId, tableId)
            floorDao.updateFloorLayoutJsonByCleanId(floorId)
        }
    }

    fun getAllTableFlowList(): Flow<List<TableList>> {
        return tableDao.getTableFlow()
    }

    suspend fun updateTableSetting(request: Map<String, Any>): NetworkResponse<AppResponse<LoginResponse>> {
        return apiService.updateTableSetting(request)
    }


}
