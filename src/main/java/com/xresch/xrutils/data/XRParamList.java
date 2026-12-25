package com.xresch.xrutils.data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**************************************************************************************************************
 * A simple class to make a collection of XRParams and convert them to JSON etc.
 * 
 * @author Reto Scheiwiller, (c) Copyright 2026
 * @license MIT License
 * 
 **************************************************************************************************************/

public class XRParamList {
	
	private LinkedHashMap<String, XRParam> paramsMap = null;

	/******************************************************************************************************
	 * Create a Parameter List from a JsonArray.
	 * 
	 ******************************************************************************************************/
	public XRParamList(JsonArray array) {
		super();

		for(JsonElement element : array) {
			
			if(element.isJsonObject()) {
			
				XRParam param = new XRParam(element.getAsJsonObject());
				paramsMap.put(param.name(), param);
			}
		}

	}
	
	/******************************************************************************************************
	 * Create a Parameter List.
	 * 
	 ******************************************************************************************************/
	public XRParamList() {
		super();
	}
	
	/******************************************************************************************************
	 * Returns the internal map which holds the list of parameters.
	 * Changes to the map will affect this instance.
	 * 
	 * @param XRParam
	 * @return map
	 ******************************************************************************************************/
	public LinkedHashMap<String, XRParam> paramsMap() {
		
		return paramsMap;
	}
	
	/******************************************************************************************************
	 * Return the parameter with the specified name.
	 * 
	 * @param paramName
	 * @return XRParam or null if not in the list.
	 ******************************************************************************************************/
	public XRParam param(String paramName) {
		return paramsMap.get(paramName);
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return XRValue for the specified parameter
	 ******************************************************************************************************/
	public XRValue value(String paramName) {
		if(! paramsMap.containsKey(paramName) ) { return XRValue.newNull(); }
		return paramsMap.get(paramName).value();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public String valueAsString(String paramName) {
		return value(paramName).getAsString();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public ArrayList<String> valueAsStringArray(String paramName) {
		return value(paramName).getAsStringArray();
	}

	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public Boolean valueAsBoolean(String paramName) {
		return value(paramName).getAsBoolean();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public Integer valueAsInt(String paramName) {
		return value(paramName).getAsInt();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public Long valueAsLong(String paramName) {
		return value(paramName).getAsLong();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public Float valueAsFloat(String paramName) {
		return value(paramName).getAsFloat();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public Double valueAsDouble(String paramName) {
		return value(paramName).getAsDouble();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public BigDecimal valueAsBigDecimal(String paramName) {
		return value(paramName).getAsBigDecimal();
	}
	
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public Number valueAsNumber(String paramName) {
		return value(paramName).getAsNumber();
	}
	

	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public JsonObject valueAsJsonObject(String paramName) {
		return value(paramName).getAsJsonObject();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public JsonArray valueAsJsonArray(String paramName) {
		return value(paramName).getAsJsonArray();
	}
	
	/******************************************************************************************************
	 * Return the value of the parameter with the specified name, following these priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @param paramName
	 * @return value or null
	 ******************************************************************************************************/
	public JsonElement valueAsJsonElement(String paramName) {
		return value(paramName).getAsJsonElement();
	}
	
	/******************************************************************************************************
	 * Add a XRParam to this list. Does nothing if the input is null.
	 * 
	 * @param XRParam
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParamList addParam(XRParam param) {
		
		if(param == null) { return null; }
		
		paramsMap.put(param.name(), param);
		
		return this;
	}
	
	/******************************************************************************************************
	 * Add one or more param to this list. Does nothing if the input is null.
	 * 
	 * @param XRParam
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParamList addParams(XRParam... params) {
		
		if(params == null) { return null; }
		
		for(XRParam param : params) {
			paramsMap.put(param.name(), param);
		}
		
		return this;
	}
	
	/******************************************************************************************************
	 * Adds another list of Params to this list. Does nothing if the input is null.
	 * 
	 * @param XRParam
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParamList addParams(XRParamList paramList) {
		
		if(paramList == null) { return null; }
		
		paramsMap.putAll(paramList.paramsMap());

		return this;
	}
	
	/******************************************************************************************************
	 * 
	 ******************************************************************************************************/
	public JsonArray toJson() {
		JsonArray array = new JsonArray();
		
		for(XRParam entry : paramsMap.values()) {
			
			if(entry != null) {
				array.add(entry.toJson());
			}
		}

		return array;
	}
	
	
	
	
	
	
}
