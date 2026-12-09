package com.ancientlightstudios.simplegen

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.InputStream


class HtmlParser : DataParser {
    override val supportedDataFormats: Set<String> = setOf("text/html")
    lateinit var settings: Map<String, Any>

    override fun init(configuration: Map<String, Any>) {
        // html settings are map below the "html" key in the configuration
        @Suppress("UNCHECKED_CAST")
        settings = configuration["html"] as? Map<String, Any> ?: mapOf()
    }

    override fun parse(stream: InputStream, origin: String, configuration: Map<String, Any>): Map<String, Any> {

        val mergedSettings = settings + configuration

        val extractNestedText = booleanOrDefault(mergedSettings["extractNestedText"], true)
        val extractNestedHtml = booleanOrDefault(mergedSettings["extractNestedHtml"], false)

        val document = Jsoup.parse(stream, "UTF-8", origin)
        val contentMap = mutableMapOf<String, Any>()
        val root = document.root().firstElementChild() ?: return contentMap
        convertElement(root, contentMap, extractNestedText, extractNestedHtml)

        return mapOf("entries" to listOf(mapOf("origin" to origin, "content" to contentMap)))
    }


    private fun convertElement(
        element: Element,
        result: MutableMap<String, Any>,
        extractNestedText: Boolean,
        extractNestedHtml: Boolean
    ) {
        val name = element.tagName()
        val attributes = element.attributes()
        val children = element.children()

        val elementMap = mutableMapOf<String, Any>()
        result[name] = elementMap

        // put all element attributes into the element map
        for (attribute in attributes) {
            elementMap[attribute.key] = attribute.value
        }

        // put the text into the element map under the @text key
        elementMap["@text"] = element.ownText()
        if (extractNestedText) {
            elementMap["@nestedText"] = element.text()
        }
        if (extractNestedHtml) {
            elementMap["@nestedHtml"] = element.html()
        }

        // put all children into the element map as an array under the '>' key
        // and recursively convert them
        if (children.isNotEmpty()) {
            val childrenArray = mutableListOf<Any>()
            elementMap[">"] = childrenArray
            for (child in children) {
                val childMap = mutableMapOf<String, Any>()
                childrenArray.add(childMap)
                convertElement(child, childMap, extractNestedText, extractNestedHtml)
            }
        }
    }
}