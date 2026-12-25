package com.xresch.xrutils.test.data;

import java.util.LinkedHashMap;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.xresch.xrutils.base.XR;
import com.xresch.xrutils.data.XRParam;
import com.xresch.xrutils.data.XRParam.XRParamType;
import com.xresch.xrutils.data.XRParamList;
import com.xresch.xrutils.data.XRValue;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

/**************************************************************************************************************
 * @author Reto Scheiwiller, (c) Copyright 2026
 * @license MIT License
 * 
 **************************************************************************************************************/
@ExtendWith(SystemStubsExtension.class)
public class TestXRParam {
	
	@SystemStub
	private EnvironmentVariables environmentVariables;
		
	/*****************************************************************
	 * 
	 *****************************************************************/
	@Test
	public void test_Param(){

		//----------------------------------
		// Check Wrong names
		Assertions.assertThrows(
				  IllegalArgumentException.class
				, () -> { new XRParam(XRParamType.TEXT, "my param"); }
				, "Param name cannot contain whitespace."
		);
		
		Assertions.assertThrows(
				  IllegalArgumentException.class
				, () -> { new XRParam(XRParamType.TEXT, "my param!"); }
				, "Param name cannot contain special chars."
		);
		
		Assertions.assertDoesNotThrow(
				  () -> { new XRParam(XRParamType.TEXT, "My_Special-Param"); }
				, "Param name can contain a-z,A-Z, '-' and '_'."
		);
		
		//----------------------------------
		// Check Basic Initialization
		XRParam param = new XRParam(XRParamType.TEXT, "my_param")
							.description("A parameter for testing.")
							//.defaultValue(XRValue.newString("The Default"))
						;
		
		Assertions.assertEquals(XRParamType.TEXT, param.type() );
		Assertions.assertEquals("my_param", param.name() );
		Assertions.assertEquals("My Param", param.label());
		Assertions.assertEquals("A parameter for testing.", param.description());
		Assertions.assertEquals(true, param.defaultValue().isNull());
		
		//----------------------------------
		// Check Default Value
		param.defaultValue( XRValue.newFromString("My Default") );
		
		Assertions.assertEquals("My Default", param.defaultValue().getAsString());
		Assertions.assertEquals("My Default", param.value().getAsString());
		
		//----------------------------------
		// Check Value
		param.value( XRValue.newFromString("Actual Value") );
		
		Assertions.assertEquals("My Default", param.defaultValue().getAsString());
		Assertions.assertEquals("Actual Value", param.value().getAsString());
		
		//----------------------------------
		// Check Options
		param.addOption("myValue", "My Label");
		param.addOption("chooseThis", "Choose This");
		param.addOption("optionThree", "Option 3");
		
		LinkedHashMap<String, String> options = param.getOptions();
		Assertions.assertEquals(3, options.size());
		Assertions.assertEquals("My Label", options.get("myValue"));
		Assertions.assertEquals("Choose This", options.get("chooseThis"));
		Assertions.assertEquals("Option 3", options.get("optionThree"));
		
		//----------------------------------
		// Check JSON String
		JsonObject object = param.toJson();
		String json = XR.JSON.toJSONPretty(object);
		System.out.println("=========================");
		System.out.println(json);
		
		Assertions.assertEquals(true,json.contains("type"));
		Assertions.assertEquals(true,json.contains("name"));
		Assertions.assertEquals(true,json.contains("description"));
		Assertions.assertEquals(true,json.contains("defaultValue"));
		Assertions.assertEquals(true,json.contains("value"));
		Assertions.assertEquals(true,json.contains("options"));
		
		Assertions.assertEquals(true,json.contains("TEXT"));
		Assertions.assertEquals(true,json.contains("my_param"));
		Assertions.assertEquals(true,json.contains("A parameter for testing."));
		Assertions.assertEquals(true,json.contains("My Default"));
		Assertions.assertEquals(true,json.contains("Actual Value"));
		Assertions.assertEquals(true,json.contains("Choose This"));
		
		//----------------------------------
		// Check From JSON
		XRParam paramFromJson = new XRParam(object);
		String jsonNew = XR.JSON.toJSONPretty(paramFromJson.toJson());
		System.out.println("=========================");
		System.out.println(jsonNew);
		
		Assertions.assertEquals(json, jsonNew);
	}
	
	/*****************************************************************
	 * 
	 *****************************************************************/
	@Test
	public void test_ArgsAndEnvVars(){
		
		String paramName = "myArgParam";
		XRParam param = new XRParam(XRParamType.TEXT, paramName)
				.description("A parameter for testing command line args.")
				.defaultValue(XRValue.newString("The Default"))
			;
		
		Assertions.assertEquals("The Default", param.value().toString() );
		
		//----------------------------------
		// Check Env Variable
		environmentVariables.set(paramName, "MyEnvValue");
		
		Assertions.assertEquals("MyEnvValue", param.value().toString(), "Env Var override default value." );
		
		//----------------------------------
		// Check System Properties	
		System.setProperty(paramName, "MySyspropValue");
		
		Assertions.assertEquals("MySyspropValue", param.value().toString(), "CLI Args higher Prio than Env Vars." );
		
		//----------------------------------
		// Check Value Priority
		param.value("HighestPriority");
		Assertions.assertEquals("HighestPriority", param.value().toString(), "Direct Value has highest priority." );
	
	}
	
	/*****************************************************************
	 * 
	 *****************************************************************/
	@Test
	public void test_ParamList(){
		
		//---------------------------------
		// Check Create and Read params
		
		XRParamList paramList = new XRParamList();
		
		paramList.addParamText("environment", "TEST", "Define the environment for the test.");
		paramList.addParamBoolean("useAgents", true, "Toggle distributing tests onto agents.");
		paramList.addParamNumber("agentCount", 12, "Amount of agents to use.");
		paramList.addParamSelect("chooseMe", "Tiramisu", "Amount of agents to use.")
								.addOption("Tiramisu")	
								.addOption("Panna Cotta")	
								.addOption("Gelato")	
								.addOption("Panettone")	
								;
		
		Assertions.assertEquals("TEST", paramList.valueAsString("environment"));
		Assertions.assertEquals(true, paramList.valueAsBoolean("useAgents"));
		Assertions.assertEquals(12, paramList.valueAsInt("agentCount"));
		Assertions.assertEquals("Tiramisu", paramList.valueAsString("chooseMe"));
		
		//---------------------------------
		// Update Params
		paramList.value("environment", "PROD");
		paramList.value("useAgents", false);
		paramList.value("agentCount", 44);
		paramList.value("chooseMe", "Panna Cotta");
		
		Assertions.assertEquals("PROD", paramList.valueAsString("environment"));
		Assertions.assertEquals(false, paramList.valueAsBoolean("useAgents"));
		Assertions.assertEquals(44, paramList.valueAsInt("agentCount"));
		Assertions.assertEquals("Panna Cotta", paramList.valueAsString("chooseMe"));
		
		//----------------------------------
		// Check JSON String
		JsonArray array = paramList.toJson();
		String json = XR.JSON.toJSONPretty(array);
		System.out.println("=========================");
		System.out.println(json);
		
		Assertions.assertEquals(true,json.contains("environment"));
		Assertions.assertEquals(true,json.contains("useAgents"));
		Assertions.assertEquals(true,json.contains("agentCount"));
		Assertions.assertEquals(true,json.contains("chooseMe"));
		Assertions.assertEquals(true,json.contains("Tiramisu"));
		
		//----------------------------------
		// Check From JSON
		XRParamList paramFromJson = new XRParamList(array);
		String jsonNew = XR.JSON.toJSONPretty(paramFromJson.toJson());
		System.out.println("=========================");
		System.out.println(jsonNew);
		
		Assertions.assertEquals(json, jsonNew);
	}
	
	
}