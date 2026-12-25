package com.xresch.xrutils.data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xresch.xrutils.base.XR;

/**************************************************************************************************************
 * A class that can be used to define parameters for users.
 * 
 * This class will read the value in the following priority:
 * <ul>
 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
 * </ul>
 * 
 * You can also pass Json Strings. If you do so throught CLI Args or Env Vars, you can also pass it Base64 encoded
 * to not run into troubles with blanks and quotes. To do so add a prefix like "base64:{encodedString}".
 * 
 * @author Reto Scheiwiller, (c) Copyright 2026
 * @license MIT License
 * 
 **************************************************************************************************************/

public class XRParam {
	
	private XRParamType type;
	private XRValue defaultValue = XRValue.newNull(); // used in case value is null
	private XRValue value = null;
	
	private String name = null; // the name of the parameter used in code
	private String label = null; // the label of the parameter that is used on the UI
	private String description = null; // the description of the parameter
	
	@SuppressWarnings("rawtypes")
	private LinkedHashMap<String,String> valueLabelOptions = null;
	
	public static final String BASE64_PREFIX = "base64:";
	
	/******************************************************************************************************
	 * 
	 ******************************************************************************************************/
	public enum XRParamType{
		  NUMBER
		, TEXT
		, BOOLEAN
		, SELECT
	}
	
	/******************************************************************************************************
	 * Create a Parameter.
	 * 
	 ******************************************************************************************************/
	public XRParam(JsonObject object) {
		super();

		String typeString = object.get("type").getAsString();

		XRParamType type = XRParamType.valueOf(typeString.toUpperCase());
		this.type = type;
		
		name = object.get("name").getAsString();
		description = object.get("description").getAsString();
		
		defaultValue = XRValue.newFromJsonElement( object.get("defaultValue") );
		value = XRValue.newFromJsonElement( object.get("value") );
		

		valueLabelOptions = XR.JSON.fromJsonToLinkedHashMap( object.get("options").getAsJsonObject());

	}
	
	/******************************************************************************************************
	 * Create a Parameter.
	 * 
	 ******************************************************************************************************/
	public XRParam(XRParamType type, String name) {
		super();
		this.type(type);
		
		this.name(name);
		this.label = XR.Text.fieldNameToLabel(name);
	}
	
	/******************************************************************************************************
	 * Return the type for this parameter.
	 * 
	 * @return name, could be null
	 ******************************************************************************************************/
	public XRParamType type() {
		return type;
	}

	/******************************************************************************************************
	 * Set the type for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam type(XRParamType type) {
		this.type = type;
		return this;
	}

	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or XRValue.newNull(), never Java null
	 * 
	 ******************************************************************************************************/
	public XRValue value() {
		
		//===============================================
		// Return Value if set
		//===============================================
		if(value != null) {		
			return value; 
		}
		
		//===============================================
		// Retrieve value from Command Line or Env Vars
		//===============================================
		String property = System.getProperty(this.name(), null);
		
		if(property == null) {
			property = System.getenv(this.name());
		}

		if(property != null) {
			
			//-------------------------------
			// Sanitize
			// Strip double quotes because linux/windows seem to once again have differences
			property = property
						.replaceAll("^\"|\"$", "")
						.replaceAll("^\"|\"$", "")
						;
			
			//-------------------------------
			// Decode
			if(property.startsWith(BASE64_PREFIX)) {
				property = property.replaceFirst(BASE64_PREFIX, "");
				property = new String( Base64.getDecoder().decode(property) );
			}
			
			return XRValue.newFromString(property);
		}
		
		//===============================================
		// Return Default or Null
		//===============================================
		if(defaultValue != null) {		
			return defaultValue; 
		}
		
		return XRValue.newNull();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public String valueAsString() {
		return this.value().getAsString();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public ArrayList<String> valueAsStringArray() {
		return this.value().getAsStringArray();
	}
	
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public String valueAsBoolean() {
		return this.value().getAsString();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public Integer valueAsInt() {
		return this.value().getAsInt();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public Long valueAsLong() {
		return this.value().getAsLong();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public Double valueAsDouble() {
		return this.value().getAsDouble();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public Float valueAsFloat() {
		return this.value().getAsFloat();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public Number valueAsNumber() {
		return this.value().getAsNumber();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public BigDecimal valueAsBigDecimal() {
		return this.value().getAsBigDecimal();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public JsonObject valueAsJsonObject() {
		return this.value().getAsJsonObject();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public JsonArray valueAsJsonArray() {
		return this.value().getAsJsonArray();
	}
	
	/******************************************************************************************************
	 * Returns the value of this parameter with the following priorities:
	 * <ul>
	 *   <li><b>Value:&nbsp;</b>Value set with method XRParam.value(value).</li>
	 *   <li><b>CLI Args:&nbsp;</b>Value set through command line with -D{paramName}={paramValue}</li>
	 *   <li><b>Env Variable:&nbsp;</b>Value set through environment variables using {paramName}</li>
	 *   <li><b>Default Value:&nbsp;</b>Value set as default using XRParam.defaultValue(value)</li>
	 *   <li><b>Null Value:&nbsp;</b>Instance of XRValue.newNull()</li>
	 * </ul>
	 * 
	 * @return value or null
	 * 
	 ******************************************************************************************************/
	public JsonElement valueAsJsonElement() {
		return this.value().getAsJsonElement();
	}

	/******************************************************************************************************
	 * Set the value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam value(XRValue value) {
		this.value = value;
		return this;
	}
	
	/******************************************************************************************************
	 * Set the value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam value(String value) {
		this.value = XRValue.newString(value);
		return this;
	}
	
	/******************************************************************************************************
	 * Set the value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam value(Boolean value) {
		this.value = XRValue.newBoolean(value);
		return this;
	}
	
	/******************************************************************************************************
	 * Set the value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam value(Number value) {
		this.value = XRValue.newNumber(value);
		return this;
	}
	
	/******************************************************************************************************
	 * Set the value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam value(JsonElement value) {
		this.value = XRValue.newFromJsonElement(value);
		return this;
	}

	/******************************************************************************************************
	 * Return the default value for this parameter.
	 * 
	 * @return XRValue
	 ******************************************************************************************************/
	public XRValue defaultValue() {
		return defaultValue;
	}

	/******************************************************************************************************
	 * Set the default value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam defaultValue(XRValue defaultValue) {
		this.defaultValue = defaultValue;
		return this;
	}
	
	/******************************************************************************************************
	 * Set the default value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam defaultValue(String defaultValue) {
		this.defaultValue = XRValue.newString(defaultValue);
		return this;
	}
	
	/******************************************************************************************************
	 * Set the default value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam defaultValue(Boolean defaultValue) {
		this.defaultValue = XRValue.newBoolean(defaultValue);
		return this;
	}
	
	/******************************************************************************************************
	 * Set the default value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam defaultValue(Number defaultValue) {
		this.defaultValue = XRValue.newNumber(defaultValue);
		return this;
	}
	
	/******************************************************************************************************
	 * Set the default value for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam defaultValue(JsonElement defaultValue) {
		this.defaultValue = XRValue.newFromJsonElement(defaultValue);
		return this;
	}

	/******************************************************************************************************
	 * Return the name for this parameter.
	 * 
	 * @return name, could be null
	 ******************************************************************************************************/
	public String name() {
		return name;
	}

	/******************************************************************************************************
	 * Set the name for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam name(String name) {
		
		if(name == null) {
			throw new IllegalArgumentException("XRParam: Param name cannot be null.");
		}
		
		if( ! XR.Text.getRegexPatternCached("[a-zA-Z_-]*").matcher(name).matches() ) {
			throw new IllegalArgumentException("XRParam: Param name can only contain letters, '-' and '_'.");
		}
		this.name = name;
		return this;
	}
	
	/******************************************************************************************************
	 * Return the label for this parameter.
	 * 
	 * @return label, could be null
	 ******************************************************************************************************/
	public String label() {
		return label;
	}

	/******************************************************************************************************
	 * Set the label for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam label(String label) {
		this.label = label;
		return this;
	}

	/******************************************************************************************************
	 * Return the description for this parameter.
	 * 
	 * @return name, could be null
	 ******************************************************************************************************/
	public String description() {
		return description;
	}
	
	/******************************************************************************************************
	 * Set the description for this parameter.
	 * 
	 * @return instance for builder chain
	 ******************************************************************************************************/
	public XRParam description(String description) {
		this.description = description;
		return this;
	}
	
	/******************************************************************************************************
	 * Returns the map holding the options for this parameter. Changes to the returned map will reflect in
	 * the parameter instance.
	 * 
	 * @return LinkedHashMap with keys being the values and values the Labels of the options.
	 ******************************************************************************************************/
	public LinkedHashMap<String,String> getOptions() {		
		return valueLabelOptions;
	}
	/******************************************************************************************************
	 * Add an option for selection fields. The string representations of the provided parameters will be used. 
	 * The values will be used as labels for the options.
	 * 
	 * @param array with values
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParam addOption(Object valueAndLabel) {		
		return this.addOption(valueAndLabel, valueAndLabel);
	}
	
	/******************************************************************************************************
	 * Add an option for selection fields. The string representations of the provided parameters will be used. 
	 * The values will be used as labels for the options.
	 * 
	 * @param array with values
	 * @return instance for chaining
	 ******************************************************************************************************/
	@SuppressWarnings("unchecked")
	public XRParam addOption(Object value, Object label) {
		if(this.valueLabelOptions == null) {
			this.valueLabelOptions = new LinkedHashMap<String,String>();
		}
		
		this.valueLabelOptions.put(
					(value != null) ? value.toString() : null
				  , (label != null) ? label.toString() : null
				);
		return this;
	}
	
	/******************************************************************************************************
	 * Adds options for selection fields. The string representations of the provided parameters will be used. 
	 * The values will be used as labels for the options.
	 * 
	 * @param map with value/label pairs
	 * @return instance for chaining
	 ******************************************************************************************************/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public XRParam addOptions(HashMap valueLabelPairs) {
		if(this.valueLabelOptions == null) {
			this.valueLabelOptions = new LinkedHashMap<String,String>();
		}
		
		this.valueLabelOptions.putAll(valueLabelPairs);
		return this;
	}
	
	/******************************************************************************************************
	 * Adds options for selection fields. The string representations of the provided parameters will be used 
	 * for both the value and the label.
	 * 
	 * @param String array with options
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParam addOptions(String ...options) {

		for(String option : options) {
			this.addOption(option, option);
		}
		return this;
	}

	/******************************************************************************************************
	 * Set values for selection fields. The string representations of the provided elements will be used. 
	 * The values will be used as labels for the options.
	 * This will reset any options set with setValueLabelOptions() or addOption()..
	 * 
	 * @param array with values
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParam setOptions(Object[] options) {
		LinkedHashMap<String,String> optionsMap = new LinkedHashMap<String,String>();
		if(options != null) {
			for(Object option : options) {
				String stringValue = (option != null) ? option.toString() : null;
				optionsMap.put(stringValue, stringValue);
			}
			this.valueLabelOptions = optionsMap;
		}
		return this;
	}
	
	
	/******************************************************************************************************
	 * Set values for selection fields. The string representations of the provided elements will be used. 
	 * The values will be used as labels for the options.
	 * This will reset any options set with setValueLabelOptions() or addOption()..
	 * 
	 * @param array with values
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParam setOptions(ArrayList<String> options) {
		LinkedHashMap<String,String> optionsMap = new LinkedHashMap<String,String>();
		

		if(options != null) {
			for(String option : options) {
				optionsMap.put(option, option);
			}
			this.valueLabelOptions = optionsMap;
		}
		return this;
	}
	
	/******************************************************************************************************
	 * Set values for selection fields. The string representations of the provided elements will be used. 
	 * The values will be used as labels for the options.
	 * This will reset any options set with setValueLabelOptions() or addOption()..
	 * 
	 * @param array with values
	 * @return instance for chaining
	 ******************************************************************************************************/
	public XRParam setOptions(Set<String> options) {
		LinkedHashMap<String,String> optionsMap = new LinkedHashMap<String,String>();
		if(options != null) {
			for(String option : options) {
				optionsMap.put(option, option);
			}
			this.valueLabelOptions = optionsMap;
		}
		return this;
	}
	
	
	/******************************************************************************************************
	 * Set values for selection fields. First element in the map will be the value of the field, the second
	 * will be used as the label for the option.
	 * This will reset any options set with setOptions().
	 * 
	 * @param map with value/label pairs
	 * @return instance for chaining
	 ******************************************************************************************************/
	@SuppressWarnings("rawtypes")
	public XRParam setOptions(LinkedHashMap<String,String> valueLabelPairs) {
		this.valueLabelOptions = valueLabelPairs;
		return this;
	}
	
	/******************************************************************************************************
	 * 
	 ******************************************************************************************************/
	public JsonObject toJson() {
		JsonObject object = new JsonObject();
		object.addProperty("type", type.toString());
		object.addProperty("name", name);
		object.addProperty("description", description);
		object.addProperty("defaultValue", defaultValue.getAsString());
		object.addProperty("value", value.getAsString());
		
		if(valueLabelOptions == null) {
			object.add("options", new JsonObject());
		}else {
			object.add("options", XR.JSON.fromHashMapToJsonObject(valueLabelOptions) );
		}
		
		return object;
	}
	
	
	
	
	
	
}
