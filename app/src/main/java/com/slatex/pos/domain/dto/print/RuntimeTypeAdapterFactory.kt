package com.slatex.pos.domain.dto.print

import com.google.gson.*
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter

class RuntimeTypeAdapterFactory<T> private constructor(
    private val baseType: Class<*>,
    private val typeFieldName: String,
    private val maintainType: Boolean
) : TypeAdapterFactory {

    private val labelToSubtype: MutableMap<String, Class<out T>> = LinkedHashMap()
    private val subtypeToLabel: MutableMap<Class<out T>, String> = LinkedHashMap()

    override fun <R> create(gson: Gson, type: TypeToken<R>): TypeAdapter<R>? {
        val rawType = type.rawType as Class<*>
        if (!baseType.isAssignableFrom(rawType)) return null

        val labelToDelegate: MutableMap<String, TypeAdapter<*>> = LinkedHashMap()
        val subtypeToDelegate: MutableMap<Class<*>, TypeAdapter<*>> = LinkedHashMap()
        for ((label, subtype) in labelToSubtype) {
            val delegate = gson.getDelegateAdapter(this, TypeToken.get(subtype))
            labelToDelegate[label] = delegate
            subtypeToDelegate[subtype] = delegate
        }

        return object : TypeAdapter<R>() {
            override fun write(out: JsonWriter, value: R) {
                val srcType = value!!::class.java
                val label = subtypeToLabel[srcType as Class<out T>]
                    ?: throw JsonParseException("Subtype not registered: $srcType")
                val delegate = subtypeToDelegate[srcType] as TypeAdapter<R>
                val jsonObject = delegate.toJsonTree(value).asJsonObject

                if (maintainType) {
                    jsonObject.addProperty(typeFieldName, label)
                    gson.toJson(jsonObject, out)
                } else {
                    val clone = JsonObject()
                    clone.addProperty(typeFieldName, label)
                    for ((k, v) in jsonObject.entrySet()) {
                        clone.add(k, v)
                    }
                    gson.toJson(clone, out)
                }
            }

            override fun read(`in`: JsonReader): R {
                val jsonElement = JsonParser.parseReader(`in`)
                val jsonObject = jsonElement.asJsonObject
                val labelJson = jsonObject.get(typeFieldName)
                    ?: throw JsonParseException("Missing type field $typeFieldName")
                val label = labelJson.asString
                val delegate = labelToDelegate[label] as TypeAdapter<R>?
                    ?: throw JsonParseException("Subtype not registered: $label")
                return delegate.fromJsonTree(jsonObject)
            }
        }.nullSafe()
    }

    fun registerSubtype(type: Class<out T>, label: String): RuntimeTypeAdapterFactory<T> {
        if (labelToSubtype.containsKey(label) || subtypeToLabel.containsKey(type)) {
            throw IllegalArgumentException("Types and labels must be unique")
        }
        labelToSubtype[label] = type
        subtypeToLabel[type] = label
        return this
    }

    companion object {
        fun <T> of(baseType: Class<T>, typeFieldName: String): RuntimeTypeAdapterFactory<T> {
            return RuntimeTypeAdapterFactory(baseType, typeFieldName, false)
        }
    }
}
