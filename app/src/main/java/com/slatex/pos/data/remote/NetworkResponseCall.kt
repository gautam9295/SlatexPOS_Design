package com.slatex.pos.data.remote

import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

internal class NetworkResponseCall<S : Any>(private val call: Call<S>) : Call<NetworkResponse<S>> {

    override fun enqueue(callback: Callback<NetworkResponse<S>>) {
        return call.enqueue(object : Callback<S> {
            override fun onResponse(call: Call<S>, response: Response<S>) {
                val body = response.body()
                val code = response.code()
                //val error = response.errorBody()

                if (response.isSuccessful) {
                    if (body != null) {
                        if (body is AppResponse<*>) {
                            if (code == 200 && (body.status == 201 || body.status == 1)) {
                                //val data = body.data as AppResponse<S>
                                callback.onResponse(
                                    this@NetworkResponseCall, Response.success(
                                        NetworkResponse.Success(body)
                                    )
                                )
                            } else if (code == 401) {
                                callback.onResponse(
                                    this@NetworkResponseCall, Response.success(
                                        NetworkResponse.Error(Exception("Unauthorize"))
                                    )
                                )
                            } else {
                                callback.onResponse(
                                    this@NetworkResponseCall, Response.success(
                                        NetworkResponse.Error(Exception(body.message))
                                    )
                                )
                            }
                        } else {
                            callback.onResponse(
                                this@NetworkResponseCall, Response.success(
                                    NetworkResponse.Error(Exception("Invalid response body found!"))
                                )
                            )
                        }
                    } else {
                        // Response is successful but the body is null
                        callback.onResponse(
                            this@NetworkResponseCall, Response.success(
                                NetworkResponse.Error(Exception("No response body found!"))
                            )
                        )
                    }
                } else {
                    val message = when (code) {
                        401 -> {
                            EventBusCustom.post(
                                tag = EventType.LOGOUT_EVENT,
                                event = CommonBoolEventModel(true)
                            )
                            NetworkResponse.Error(Exception("Session Timeout!"))
                        }
                        404 -> NetworkResponse.Error(Exception("Method not found!"))
                        else -> NetworkResponse.Error(Exception("Something went wrong!"))
                    }
                    callback.onResponse(this@NetworkResponseCall, Response.success(message))
                }
            }

            override fun onFailure(call: Call<S>, throwable: Throwable) {
                callback.onResponse(
                    this@NetworkResponseCall, Response.success(
                        NetworkResponse.Error(
                            throwable
                        )
                    )
                )
            }
        })
    }

    override fun isExecuted() = call.isExecuted

    override fun clone() = NetworkResponseCall(call.clone())

    override fun isCanceled() = call.isCanceled

    override fun cancel() = call.cancel()

    override fun execute(): Response<NetworkResponse<S>> {
        throw UnsupportedOperationException("NetworkResponseCall doesn't support execute")
    }

    override fun request(): Request = call.request()

    override fun timeout(): Timeout = call.timeout()
}
