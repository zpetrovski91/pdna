package com.prtech.pdna;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.svarog.I18n;

/**
 * Class for managing and creation of custom json dedicated for React
 * environment
 * 
 *
 */
public class ReactJsonBuilder {
	/**
	 * Log4j instance used for logging
	 */
	static final Logger log4j = LogManager.getLogger(ReactJsonBuilder.class.getName());

	/**
	 * Method that retuns custom jsonSchema for the registering users
	 * 
	 * @return
	 */
	public String getRegisterUserJsonSchema() {
		String jsonSchema = "{\r\n" + "  \"title\": \"Users\",\r\n" + "  \"type\": \"object\",\r\n"
				+ "  \"properties\": {\r\n" + "    \"FIRST_NAME\": {\r\n" + "      \"type\": \"string\",\r\n"
				+ "      \"title\": \"First name\",\r\n" + "      \"maxLength\": 200\r\n" + "    },\r\n"
				+ "    \"LAST_NAME\": {\r\n" + "      \"type\": \"string\",\r\n" + "      \"title\": \"Last name\",\r\n"
				+ "      \"maxLength\": 200\r\n" + "    },\r\n" + "    \"E_MAIL\": {\r\n"
				+ "      \"type\": \"string\",\r\n" + "      \"title\": \"E-mail\",\r\n"
				+ "      \"maxLength\": 200,\r\n" + "      \"format\": \"email\"\r\n" + "    },\r\n"
				+ "    \"PASSWORD_HASH\": {\r\n" + "      \"type\": \"string\",\r\n"
				+ "      \"title\": \"Password\",\r\n" + "      \"minLength\": 5,\r\n" + "      \"maxLength\": 200\r\n"
				+ "    },\r\n" + "    \"CONFIRM_PASSWORD_HASH\": {\r\n" + "      \"type\": \"string\",\r\n"
				+ "      \"title\": \"Repeat password\",\r\n" + "      \"maxLength\": 200\r\n" + "    },\r\n"
				+ "    \"PIN\": {\r\n" + "      \"type\": \"number\",\r\n" + "      \"title\": \"PIN VAT\",\r\n"
				+ "      \"maxLength\": 50\r\n" + "    }\r\n" + "  },\r\n" + "  \"dependencies\": {},\r\n"
				+ "  \"required\": [\r\n" + "    \"FIRST_NAME\",\r\n" + "    \"LAST_NAME\",\r\n" + "    \"E_MAIL\",\r\n"
				+ "    \"PASSWORD_HASH\",\r\n" + "    \"CONFIRM_PASSWORD_HASH\"\r\n" + "  ]\r\n" + "}";
		return jsonSchema;
	}

	/**
	 * Method that returns the custom UI schema for the register user
	 * 
	 * @return
	 */
	public String getRegisterUserUiSchema() {
		String uiSchema = "{\r\n" + "  \"PASSWORD_HASH\": {\r\n" + "    \"ui:widget\": \"password\"\r\n" + "  },\r\n"
				+ "  \"CONFIRM_PASSWORD_HASH\": {\r\n" + "    \"ui:widget\": \"password\"\r\n" + "  }\r\n" + "}";
		return uiSchema;
	}

	/**
	 * Method that returns Json Schema for editing of users
	 * 
	 * @return
	 */
	public String getEditUserJsonSchema() {
		return "{\n" + "  \"title\": \"Users\",\n" + "  \"type\": \"object\",\n" + "  \"properties\": {\n"
				+ "    \"FIRST_NAME\": {\n" + "      \"type\": \"string\",\n" + "      \"title\": \"First name\",\n"
				+ "      \"maxLength\": 200\n" + "    },\n" + "    \"LAST_NAME\": {\n" + "      \"type\": \"string\",\n"
				+ "      \"title\": \"Last name\",\n" + "      \"maxLength\": 200\n" + "    },\n"
				+ "    \"E_MAIL\": {\n" + "      \"type\": \"string\",\n" + "      \"title\": \"E-mail\",\n"
				+ "      \"maxLength\": 200,\n" + "      \"format\": \"email\"\n" + "    }\n" + "  },\n"
				+ "  \"dependencies\": {},\n" + "  \"required\": [\n" + "    \"FIRST_NAME\",\n" + "    \"LAST_NAME\",\n"
				+ "    \"E_MAIL\"\n" + "  ]\n" + "}";
	}

	/**
	 * Method that returns custom jsonSchema for the location screen
	 * 
	 * @return
	 */
	public String getCustomLocationJsonSchema(String locale) {
		String jsonSchema = "{\n" + "  \"title\": \"" + I18n.getText(locale, "edit_location") + "\",\n"
				+ "  \"type\": \"object\",\n" + "  \"properties\": {\n" + "    \"LOCATION\": {\n"
				+ "      \"type\": \"string\",\n" + "      \"title\": \"" + I18n.getText(locale, "dala.location")
				+ "\",\n" + "      \"maxLength\": 100\n" + "    },\n" + "    \"LATITUDE\": {\n"
				+ "      \"type\": \"number\",\n" + "      \"title\": \"" + I18n.getText(locale, "location.latitude")
				+ "\",\n" + "      \"maximum\": 999999999999999\n" + "    },\n" + "    \"LONGITUDE\": {\n"
				+ "      \"type\": \"number\",\n" + "      \"title\": \"" + I18n.getText(locale, "location.longitude")
				+ "\",\n" + "      \"maximum\": 999999999999999\n" + "    },\n" + "    \"EXTERNAL_ID\": {\n"
				+ "      \"type\": \"number\",\n" + "      \"title\": \"" + I18n.getText(locale, "location.external_id")
				+ "\",\n" + "      \"maximum\": 999999999999999\n" + "    }\n" + "  },\n" + "  \"dependencies\": {}}";
		return jsonSchema;
	}

	/**
	 * Get custom location json schema in org unit screen
	 * 
	 * @return
	 */
	public String getCustomLocationOrgUnitJsonSchema() {
		return "{\r\n" + "  \"properties\": {\r\n" + "    \"CUSTOM_NAME\": {\r\n" + "      \"type\": \"string\",\r\n"
				+ "      \"title\": \"Location\",\r\n" + "      \"maxLength\": 100\r\n" + "    }\r\n" + "  },\r\n"
				+ "  \"dependencies\": {},\r\n" + "  \"required\": []\r\n" + "}";
	}

	/**
	 * Create Custom UI schema for location
	 * 
	 * @return
	 */
	public String getCustomLocationUiSchema() {
		return "{\n" + "  \"LOCATION\": {\n" + "    \"ui:readonly\": true\n" + "  }\n" + "}";
	}
}
