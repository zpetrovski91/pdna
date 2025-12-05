package com.prtech.pdna;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joda.time.DateTime;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.prtech.svarog.CodeList;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvConf;
import com.prtech.svarog.SvCore;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvGeometry;
import com.prtech.svarog.SvLink;
import com.prtech.svarog.SvLock;
import com.prtech.svarog.SvParameter;
import com.prtech.svarog.SvPerunInstance;
import com.prtech.svarog.SvPerunManager;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_common.ResponseHandler;
import com.prtech.svarog_common.ResponseHandler.MessageType;
import com.prtech.svarog_geojson.GeoJsonWriter;

import objects.basic.AssetClaim;
import objects.basic.AssetType;
import objects.basic.CldBasic;
import objects.basic.Currency;
import objects.basic.Disaster;
import objects.basic.DisasterClaim;
import objects.basic.Entity;
import objects.basic.Location;
import objects.calculation.ClaimCalculation;
import objects.calculation.DLCumulative;
import objects.calculation.DLIndicators;

@Path("/WsPdna")
public class WsPdna {

	static final Logger log4j = LogManager.getLogger(WsPdna.class.getName());

	private Response handleException(Exception e, ResponseHandler jrh, String message) {
		if (e instanceof SvException) {
			SvException sve = (SvException) e;
			log4j.error(sve.getFormattedMessage(), sve);
			if (sve.getLabelCode().equals(VC.error_invalid_session)) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.error_invalid_session),
						I18n.getText(VC.error_invalid_session), new JsonObject());
				return Response.status(401).entity(jrh.getAll().toString()).build();
			} else if (sve.getLabelCode().equals(VC.error_user_not_authorized)) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.error_user_not_authorized),
						I18n.getText(VC.error_user_not_authorized), new JsonObject());
				return Response.status(403).entity(jrh.getAll().toString()).build();
			}
		} else {
			log4j.error(e.getMessage(), e);
			jrh.create(MessageType.ERROR, I18n.getText(message), I18n.getText(message), new JsonObject());
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * procedure to find the type of the object, so we can use table_name or
	 * object_type when calling any Web Service
	 * 
	 * @param objectName String that could be number (ID) of the table or the name
	 *                   of the table
	 * 
	 * @return Long with ObjectType ID, 0 if we could not find the table
	 */
	public static Long findTableType(String objectName) {
		Long pobjectType = 0L;
		try {
			if (objectName != null && objectName.matches("\\d*")) {
				pobjectType = Long.parseLong(objectName);
			} else if (objectName != null) {
				pobjectType = SvCore.getTypeIdByName(objectName, null);
			}
		} catch (Exception e) {
			log4j.error("object type (table) not found: " + objectName, e);
		}
		return pobjectType;
	}

	private static DbDataObject findField(String tableName, String fieldName, SvReader svr) throws SvException {
		DbDataObject dbField = null;
		DbDataObject tableObject = SvCore.getDbtByName(tableName);

		DbDataArray dboFieldsPerTable = SvCore.getFields(tableObject.getObjectId());
		for (DbDataObject dbo : dboFieldsPerTable.getItems()) {
			if (dbo.getVal(VC.FIELD_NAME).toString().equals(fieldName)) {
				dbField = dbo;
				break;
			}
		}
		return dbField;
	}

	public static Boolean processField(String fieldName) {
		Boolean retVal = false;
		if (!VC.PKID.equalsIgnoreCase(fieldName) && !VC.GUI_METADATA.equalsIgnoreCase(fieldName)
				&& !"CENTROID".equalsIgnoreCase(fieldName) && !"GEOM".equalsIgnoreCase(fieldName))
			retVal = true;
		return retVal;
	}

	private static String getLocaleId(SvReader svr) {
		String locale = SvConf.getDefaultLocale();
		try {
			if (svr.getUserLocale(SvReader.getUserBySession(svr.getSessionId())) != null) {
				DbDataObject localeObj = svr.getUserLocale(SvReader.getUserBySession(svr.getSessionId()));
				if (localeObj.getVal("LOCALE_ID").toString() != null)
					locale = localeObj.getVal("LOCALE_ID").toString();
			}
		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
		}
		return locale;
	}

	public JsonObject getReactGuiDataByField(DbDataObject field) {
		JsonObject guiMetadata = null;
		if (field.getVal(VC.GUI_METADATA) != null)
			guiMetadata = (new Gson()).fromJson(field.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
		JsonObject jsonreactGUI = null;
		if (guiMetadata != null && guiMetadata.has(VC.REACT))
			jsonreactGUI = (JsonObject) guiMetadata.get(VC.REACT);
		return jsonreactGUI;
	}

	public static JsonObject getGuiMetaDataReactRepoFields(DbDataObject table) {
		JsonObject guiMetadata = null;
		if (table.getVal(VC.GUI_METADATA) != null)
			guiMetadata = (new Gson()).fromJson(table.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
		JsonObject jsonreactGUI = null;
		if (guiMetadata != null && guiMetadata.has("REPO_FIELDS"))
			jsonreactGUI = (JsonObject) guiMetadata.get("REPO_FIELDS");
		return jsonreactGUI;
	}

	private Long getFieldScaleFromGuiMetaData(DbDataObject field) {
		JsonObject guiMetadata = null;
		if (field.getVal(VC.GUI_METADATA) != null)
			guiMetadata = (new Gson()).fromJson(field.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
		Long jsonGUI = null;
		if (guiMetadata != null && guiMetadata.has(VC.FIELD_SCALE.toLowerCase()))
			jsonGUI = guiMetadata.get(VC.FIELD_SCALE.toLowerCase()).getAsLong();
		return jsonGUI;
	}

	/**
	 * Method that gets the object with the dependent denormalized field sent as a
	 * parameter
	 * 
	 * @param tableName
	 * @param fieldName
	 * @param denormalizedId
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	private DbDataObject getDbDataObjectFromDenormalizedField(String tableName, String fieldName, Object denormalizedId,
			SvReader svr) throws SvException {
		DbDataObject dbo = null;

		if (denormalizedId != null) {
			if (fieldName.equals(VC.OBJECT_ID)) {
				dbo = svr.getObjectById(Long.valueOf(denormalizedId.toString()),
						SvReader.getDbtByName(tableName.toUpperCase()), null);
			} else {
				DbSearchCriterion crit = new DbSearchCriterion(fieldName.toUpperCase(), DbCompareOperand.EQUAL,
						denormalizedId);
				DbDataArray dba = svr.getObjects(crit, SvReader.getTypeIdByName(tableName), null, 0, 0);
				if (!dba.isEmpty()) {
					dbo = dba.get(0);
				}
			}
		}
		return dbo;
	}

	/**
	 * procedure to produce JsonArray with list of IDs and values with given CodeID
	 * of the list
	 * 
	 * @param plistCodeId Long Id of the list
	 * @param fieldType   String type of the field, NUMBER or NVARCHAR
	 * @param svr         connected SvReader
	 * 
	 * @return JsonArray with JsonObjects
	 */
	private static JsonArray prepareJsonCodeListById(Long plistCodeId, String fieldType, SvReader svr) {
		/*
		 * we get new CodeList and read the list of codes by the given code ID , then we
		 * create array of JosnObjects, each object has 4 items ,ID, value, text, title.
		 * Value is saved according to fieldType paramter as string or number
		 */
		JsonArray jarr = new JsonArray();
		CodeList cl = null;
		if (plistCodeId != null)
			try {
				cl = new CodeList(svr);
				HashMap<String, String> listMap;
				listMap = cl.getCodeList(getLocaleId(svr), plistCodeId, true);
				Iterator<Entry<String, String>> it = listMap.entrySet().iterator();
				while (it.hasNext()) {
					Entry<String, String> pair = it.next();
					it.remove();
					JsonObject jLeaf = new JsonObject();
					if (fieldType.equals(VC.NVARCHAR)) {
						jLeaf.addProperty(VC.ID, (String) pair.getKey());
						jLeaf.addProperty(VC.VALUE_LC, (String) pair.getKey());
					} else if (fieldType.equals(VC.NUMERIC)) {
						jLeaf.addProperty(VC.ID, Long.parseLong((String) pair.getKey()));
						jLeaf.addProperty(VC.VALUE_LC, Long.parseLong((String) pair.getKey()));
					} else if (fieldType.equals(VC.BOOLEAN)) {
						jLeaf.addProperty(VC.ID, Boolean.parseBoolean(pair.getKey()));
						jLeaf.addProperty(VC.VALUE_LC, Boolean.parseBoolean(pair.getKey()));
					}
					jLeaf.addProperty(VC.TITLE, (String) pair.getValue());
					jLeaf.addProperty(VC.TEXT, (String) pair.getValue());
					jarr.add(jLeaf);
				}
			} catch (Exception e) {
			} finally {
				if (cl != null)
					cl.release();
			}
		return jarr;
	}

	/**
	 * procedure to produce JsonArray with list of IDs and values with given
	 * GUI_METADATA to translate IDs CodeID of the list
	 * 
	 * @param guiMetadata String GUI_METADATA from the field that we want to
	 *                    generate list of dropdowns
	 * @param fieldType   String type of the field, NUMBER or NVARCHAR
	 * @param svr         connected SvReader
	 * 
	 * @return String
	 */
	private static JsonArray prepareJsonCodeListByMetadata(String guiMetadata, String fieldType, SvReader svr) {
		/*
		 * we create the code-list by gui_metadata that is saved in GUI_METADATA of the
		 * field that we process. First we read if there is "react" JsonObject, and then
		 * IDTABLE/IDGETFIELD pair that will tell us from what table and what is the
		 * name of the field that we want to show. last part is IDFIELD/IDVALUE that
		 * works as extra filter ex. we want to display all USERNAME(idgetfield) from
		 * table USERS(idtable) that are of TYPE(idfield) INTERNAL(idvalue)
		 */
		JsonArray jarr = new JsonArray();
		JsonObject jLeaf = null;
		Gson gson = new Gson();
		DbSearchExpression expr = null;
		String idSetFiels = "";
		String enumName = "";
		ArrayList<String> listNames = new ArrayList<>();
		if (guiMetadata != null && !"".equals(guiMetadata))
			try {
				JsonObject jsonObj = gson.fromJson(guiMetadata, JsonObject.class);
				JsonObject jsonreactGUI = null;
				if (jsonObj != null && jsonObj.has(VC.REACT))
					jsonreactGUI = (JsonObject) jsonObj.get(VC.REACT);
				if (jsonreactGUI != null && jsonreactGUI.has(VC.IDTABLE) && jsonreactGUI.has(VC.IDGETFIELD)) {
					// DbDataObject tableObject =
					// SvCore.getDbtByName(jsonreactGUI.get(VC.IDTABLE).getAsString());
					if (jsonreactGUI.has("idfield") && jsonreactGUI.has("idvalue")) {
						DbSearchCriterion critU = new DbSearchCriterion(jsonreactGUI.get("idfield").getAsString(),
								DbCompareOperand.EQUAL, jsonreactGUI.get("idvalue").getAsString());
						expr = new DbSearchExpression();
						expr.addDbSearchItem(critU);
					}
					DbDataArray vData = svr.getObjects(expr,
							SvReader.getTypeIdByName(jsonreactGUI.get(VC.IDTABLE).getAsString()), null, 0, 0);
					String tmpLocale = getLocaleId(svr);
					String tmpStrValue = jsonreactGUI.get(VC.IDGETFIELD).getAsString();
					// Long dontTranslate1 =
					// SvCore.getTypeIdByName("MINERALS_SUBJECTS");
					// Long dontTranslate2 =
					// SvCore.getTypeIdByName("LAND_USE_CODE");
					if (jsonreactGUI.has(VC.IDSETFIELD)) {
						idSetFiels = jsonreactGUI.get(VC.IDSETFIELD).getAsString();
					}
					for (DbDataObject item : vData.getItems()) {
						jLeaf = new JsonObject();
						if (idSetFiels.equals("")) {
							String tmpString = item.getObjectId().toString();

							if (fieldType.equals(VC.NVARCHAR)) {
								jLeaf.addProperty(VC.ID, tmpString);
								jLeaf.addProperty(VC.VALUE_LC, tmpString);
							} else if (fieldType.equals(VC.NUMERIC)) {
								jLeaf.addProperty(VC.ID, Long.parseLong(tmpString));
								jLeaf.addProperty(VC.VALUE_LC, Long.parseLong(tmpString));
							}
							tmpString = I18n.getText(tmpLocale, item.getVal(tmpStrValue).toString());
							jLeaf.addProperty(VC.TITLE, tmpString);
							jLeaf.addProperty(VC.TEXT, tmpString);
							jarr.add(jLeaf);
						} else {
							if (jsonreactGUI.get(VC.IDGETFIELD).getAsString().equalsIgnoreCase(VC.LABEL_CODE)) {
								enumName = I18n.getText(getLocaleId(svr),
										item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString());
							} else {
								enumName = item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString();
							}

							if (!listNames.contains(enumName)) {
								listNames.add(enumName);
								switch (fieldType) {
								case VC.NUMERIC:
									jLeaf.addProperty(VC.ID, Long.valueOf(item.getVal(idSetFiels).toString()));
									jLeaf.addProperty(VC.VALUE_LC, Long.valueOf(item.getVal(idSetFiels).toString()));
									break;
								default:
									jLeaf.addProperty(VC.ID, item.getVal(idSetFiels).toString());
									jLeaf.addProperty(VC.VALUE_LC, item.getVal(idSetFiels).toString());
								}
								jLeaf.addProperty(VC.TITLE, enumName);
								jLeaf.addProperty(VC.TEXT, enumName);
								jarr.add(jLeaf);
							}
						}
					}
				}
			} catch (Exception e) {
			}
		return jarr;
	}

	/**
	 * procedure to translate all data from JsonObject, or put default if there is
	 * no GUI metadata for the field
	 * 
	 * @param jsonreactGUI JsonObject that contains all metadata for the field like
	 *                     editable, sort, resize, default size
	 * 
	 * @return JsonObject with all data packed for display Json
	 * 
	 *         if there is not any info in GUI_METADATA we set default options:
	 *         field has filter and resize. if there is a GUI_METADATA for some
	 *         field we try to process it usually get the filter of the column, or
	 *         if it should be editable or resize. if the field is set not visible
	 *         we actually don't put anything for this field, so it will stay hidden
	 */
	public static JsonObject prepareJsonGUI1(JsonObject jsonreactGUI) {
		JsonObject jData = new JsonObject();
		if (jsonreactGUI == null) {
			jData.addProperty(VC.FILTERABLE, true);
			jData.addProperty(VC.RESIZABLE, true);
		} else {
			jData = jsonreactGUI;
			if (jData.has(VC.INLINE_EDITABLE) && jData.get(VC.INLINE_EDITABLE).getAsBoolean()) {
				jData.addProperty(VC.EDITABLE, true);
			} else
				jData.addProperty(VC.EDITABLE, false);
			jData.remove(VC.INLINE_EDITABLE);
			jData.remove(VC.UISCHEMA);
		}
		return jData;
	}

	/**
	 * procedure to produce JsonObject with list of codes from SVAROG_CODES with
	 * DbDataObject
	 * 
	 * create list of drop-down pairs Id - Label to be displayed as translation to
	 * the ID that we have in database. if the Code exist we get all the options
	 * that we need to display and put them in a string (optionsBuilder). we can use
	 * 2 types for drop-down but atm DropDownFormatter is the best. if the field is
	 * editable we must also add editorType with the same options that we used for
	 * Formatter
	 * 
	 * @param tmpField      DbDataObject Object for which we want to get the
	 *                      code-list
	 * @param formaterType  int Formatter type 1 is Auto-complete, 2 is drop down
	 *                      formatter
	 * @param editableField Boolean if set to true the field will be editable and
	 *                      the dropdowns will be available, if set to false it will
	 *                      work as translator from ID to display name
	 * @param svr           connected SvReader
	 * 
	 * @return JsonObject
	 */
	public static JsonObject prepareJsonCodeList1(DbDataObject tmpField, int formaterType, Boolean editableField,
			SvReader svr) {
		JsonObject jData = new JsonObject();
		if (tmpField != null) {
			Long plistCodeId = (Long) tmpField.getVal(VC.CODE_LIST_ID);
			/*
			 * when using forms/documents type is string, but on normal table fields type
			 * could be number , or something else. we try to get list by code, if we get 0
			 * results we also try by gui_metadata. if field can be edited we must include
			 * all codes in editorOptions, and put editorType
			 */
			String fieldType = VC.NVARCHAR;
			if (tmpField.getVal(VC.FIELD_TYPE) != null)
				fieldType = tmpField.getVal(VC.FIELD_TYPE).toString();
			String guiMetadata = "";
			if (tmpField.getVal(VC.GUI_METADATA) != null)
				guiMetadata = tmpField.getVal(VC.GUI_METADATA).toString();
			JsonArray jarr = prepareJsonCodeListById(plistCodeId, fieldType, svr);
			if (jarr.size() == 0)
				jarr = prepareJsonCodeListByMetadata(guiMetadata, fieldType, svr);
			if (jarr.size() > 0) {
				switch (formaterType) {
				case 1:
					jData.addProperty("editorType", "AutoCompleteEditor");
					break;
				case 2:
					jData.addProperty("formatterType", "DropDownFormatter");
					if (editableField)
						jData.addProperty("editorType", "DropDownEditor");
					break;
				default:
				}
				if (editableField)
					jData.add("editorOptions", jarr);
				jData.add("formatterOptions", jarr);
			}
		}
		return jData;
	}

	public static JsonObject prepareObjectField1(String tableName, String type, DbDataObject oField, SvReader svr) {
		/*
		 * prepare the FieldList part of the field object, all the drop-downs or edit
		 * options, and all properties that can be read from GUI_METADATA of the field
		 * or from CODE_LIST_ID if it exist for the field, in the end
		 */
		JsonObject jsonreactGUI = null;
		Long width = 0L;
		Gson gson = new Gson();
		Boolean visiblefield = true;
		Boolean sortablefield = false;
		JsonObject jData = new JsonObject();
		// try to get react metadata and visibility of the field
		JsonObject jsonObj = null;
		try {
			if (oField.getVal(VC.GUI_METADATA) != null && !"".equals(oField.getVal(VC.GUI_METADATA)))
				jsonObj = gson.fromJson(oField.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
		} catch (Exception e) {
		}
		if (jsonObj != null && jsonObj.has(VC.REACT)) {
			jsonreactGUI = (JsonObject) jsonObj.get(VC.REACT);
			if (jsonreactGUI != null && jsonreactGUI.has(VC.VISIBLE))
				visiblefield = jsonreactGUI.get(VC.VISIBLE).getAsBoolean();
			if (jsonreactGUI != null && jsonreactGUI.has(VC.WIDTH))
				width = jsonreactGUI.get(VC.WIDTH).getAsLong();
			if (jsonreactGUI != null && jsonreactGUI.has(VC.SORTABLE))
				sortablefield = jsonreactGUI.get(VC.SORTABLE).getAsBoolean();
		} else {
			// if there is no react metadata we just show the field :(
			jsonreactGUI = null;
			visiblefield = true;
		}
		if (visiblefield) {
			jData.addProperty("key", tableName + "." + oField.getVal(VC.FIELD_NAME));
			jData.addProperty(VC.TABLE_NAME, tableName);
			jData.addProperty(VC.FIELD_NAME, oField.getVal(VC.FIELD_NAME).toString());
			String fieldType = "";
			if (oField.getVal(VC.FIELD_TYPE) != null)
				fieldType = oField.getVal(VC.FIELD_TYPE).toString();
			switch (fieldType.toUpperCase()) {
			case "DATE":
				jData.addProperty("datetype", "shortdate");
				break;
			case "TIMESTAMP":
			case "DATETIME":
				jData.addProperty("datetype", "longdate");
				break;
			default:
			}
			// set custom field name (label)
			String name = VC.EMPTY_STRING;
			if (tableName.equals(VC.ENTITY) && type.equals(VC.legal)
					&& oField.getVal(VC.FIELD_NAME).equals(VC.BIRTH_DATE)) {
				name = I18n.getText(getLocaleId(svr), "entity.type.establishment_date");
			} else {
				// get default
				name = I18n.getText(getLocaleId(svr), oField.getVal(VC.LABEL_CODE).toString());
			}
			jData.addProperty("name", name);
			if (width > 0)
				jData.addProperty(VC.WIDTH, width);
			if (sortablefield)
				jData.addProperty(VC.SORTABLE, sortablefield);
			for (Map.Entry<String, JsonElement> entry : prepareJsonCodeList1(oField, 2, true, svr).entrySet()) {
				jData.add(entry.getKey(), entry.getValue());
			}
			for (Map.Entry<String, JsonElement> entry : prepareJsonGUI1(jsonreactGUI).entrySet()) {
				jData.add(entry.getKey(), entry.getValue());
			}
		}
		return jData;
	}

	public static JsonArray prepareSvarogFields1(String tableName, SvReader svr) {
		/*
		 * prepare all that can be displayed on the grid, we loop over all fields, read
		 * their GUI_METADATA and make them visible or hidden according to it, we also
		 * translate the label_code into label_text for better display
		 */
		return prepareSvarogFieldsFull(tableName, false, svr);
	}

	public static JsonArray prepareSvarogFieldsFull(String tableName, Boolean overrideShow, SvReader svr) {
		/*
		 * prepare all that can be displayed on the grid, we loop over all fields, read
		 * their GUI_METADATA and make them visible or hidden according to it, we also
		 * translate the label_code into label_text for better display
		 */
		JsonArray jArray = new JsonArray();
		DbDataArray vsvarogfieldsArray = SvCore.getRepoDbtFields();
		JsonObject jsonObj = null;
		JsonObject jsonreactGUI = null;
		Gson gson = new Gson();
		DbDataObject tableObject = SvCore.getDbtByName(tableName);
		JsonObject guiMetaDataRepoFields = getGuiMetaDataReactRepoFields(tableObject);
		if (vsvarogfieldsArray != null)
			for (DbDataObject field : vsvarogfieldsArray.getItems()) {
				jsonreactGUI = null;
				if (guiMetaDataRepoFields != null) {
					if (!guiMetaDataRepoFields.has(field.getVal(VC.FIELD_NAME).toString())) {
						continue;
					} else {
						jsonreactGUI = guiMetaDataRepoFields.get(field.getVal(VC.FIELD_NAME).toString())
								.getAsJsonObject();
					}

				}
				JsonObject jLeaf = new JsonObject();
				jsonObj = null;
				Boolean editableField = false;
				jLeaf.addProperty("key", tableName + "." + field.getVal(VC.FIELD_NAME).toString());
				jLeaf.addProperty(VC.TABLE_NAME, tableName);
				jLeaf.addProperty(VC.FIELD_NAME, field.getVal(VC.FIELD_NAME).toString());

				if ("DATE".equalsIgnoreCase(field.getVal(VC.FIELD_TYPE).toString())
						|| "DATETIME".equalsIgnoreCase(field.getVal(VC.FIELD_TYPE).toString())
						|| "TIMESTAMP".equalsIgnoreCase(field.getVal(VC.FIELD_TYPE).toString()))
					jLeaf.addProperty("datetype", "longdate");

				// if field is found get the GUI metadata for it
				jLeaf.addProperty("name", I18n.getText(getLocaleId(svr), field.getVal(VC.LABEL_CODE).toString()));
				try {
					if (field.getVal(VC.GUI_METADATA) != null)
						jsonObj = gson.fromJson(field.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
				} catch (Exception e) {
					// there is no GUI_METADATA
				}
				if ((jsonObj != null && jsonObj.has(VC.REACT))
						|| (jsonreactGUI != null && jsonreactGUI.has(VC.REACT))) {
					if (jsonreactGUI != null)
						jsonreactGUI = (JsonObject) jsonreactGUI.get(VC.REACT);
					else
						jsonreactGUI = (JsonObject) jsonObj.get(VC.REACT);
					if (jsonreactGUI != null && jsonreactGUI.has(VC.EDITABLE))
						editableField = jsonreactGUI.get(VC.EDITABLE).getAsBoolean();
					if (jsonreactGUI != null && jsonreactGUI.has(VC.WIDTH))
						jLeaf.addProperty(VC.WIDTH, jsonreactGUI.get(VC.WIDTH).getAsLong());
					if (jsonreactGUI != null && jsonreactGUI.has(VC.SORTABLE))
						jLeaf.addProperty(VC.SORTABLE, jsonreactGUI.get(VC.SORTABLE).getAsBoolean());
				} else {
					editableField = false;
				}
				// find if there is codelist on the field and translate it
				// to name/code if there is nothing return value is
				// empty string
				for (Map.Entry<String, JsonElement> entry : prepareJsonCodeList1(field, 2, editableField, svr)
						.entrySet())
					jLeaf.add(entry.getKey(), entry.getValue());
				// prepare and translate any GUI metadata that we found, if
				// there is none we prepare standard view/display
				for (Map.Entry<String, JsonElement> entry : prepareJsonGUI1(jsonreactGUI).entrySet()) {
					jLeaf.add(entry.getKey(), entry.getValue());
				}

				if ((overrideShow || (jsonreactGUI != null && jsonreactGUI.has(VC.VISIBLE)
						&& jsonreactGUI.get(VC.VISIBLE).getAsBoolean()))
						|| (tableName.equals(VC.CURRENCY) && (field.getVal(VC.FIELD_NAME).equals("USER_ID")
								|| field.getVal(VC.FIELD_NAME).equals("DT_INSERT")))) {
					jArray.add(jLeaf);
				}
			}
		return jArray;
	}

	private JsonObject prepareFormJsonGroup(DbDataObject tmpObject, String customFieldName, JsonObject jFields,
			DbDataObject assetType, JsonObject jLeaf, String table_name, String locale) {
		Gson gson = new Gson();
		DbReader dbr = new DbReader();
		String tmpField = VC.EMPTY_STRING;
		if (customFieldName.equals(VC.EMPTY_STRING)) {
			tmpField = tmpObject.getVal(VC.FIELD_NAME).toString();
		} else {
			tmpField = customFieldName;
		}
		Boolean grouppathfound = false;
		boolean ignoreTitle = false;
		boolean addCustomRequiredFields = false;
		JsonObject jsonreactGUI = null;
		String groupPath = null;
		JsonObject groupValues = new JsonObject();
		JsonObject groupProperties;
		JsonObject guiMetadata = null;
		String assetTypeCategory = VC.EMPTY_STRING;
		String assetTypeType = VC.EMPTY_STRING;
		if (assetType.getVal(VC.CATEGORY) != null) {
			assetTypeCategory = assetType.getVal(VC.CATEGORY).toString();
		}
		if (assetType.getVal(VC.TYPE) != null) {
			assetTypeType = assetType.getVal(VC.TYPE).toString();
		}
		List<String> customRequiredFields = new ArrayList<>();
		List<String> damagedDestroyedUnitSectionLAbelCodes = dbr
				.getAssetClaimDamagedDestoyedUnitsSectionLabelCodes(assetTypeCategory);
		List<String> assetClaimLocationInfoSectionLabelCodes = dbr.getAssetClaimLocationInfoSectionLabelCodes();
		try {
			if (tmpObject.getVal(VC.GUI_METADATA) != null)
				guiMetadata = gson.fromJson(tmpObject.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
		} catch (Exception Ex) {
		}
		// try to load already existing group /part
		if ((guiMetadata != null && guiMetadata.has(VC.REACT))) {
			jsonreactGUI = (JsonObject) guiMetadata.get(VC.REACT);
			if (jsonreactGUI != null && jsonreactGUI.has(VC.GROUPPATH)) {
				groupPath = jsonreactGUI.get(VC.GROUPPATH).getAsString();
			}
			if (table_name.equals(VC.ASSET_CLAIM)) {
				if (damagedDestroyedUnitSectionLAbelCodes.contains(tmpObject.getVal(VC.LABEL_CODE))) {
					customRequiredFields.add(VC.COMMODITY_OR_ASSET);
					customRequiredFields.add(VC.DESTROYED_UNITS);
					switch (assetTypeCategory) {
					case VC.codeValue_11:
					case VC.codeValue_12:
					case VC.codeValue_21:
					case VC.codeValue_41:
					case VC.codeValue_51:
						customRequiredFields.add(VC.DAMAGED_UNITS);
						break;
					case VC.codeValue_31:
						switch (assetTypeType) {
						case VC.codeValue_311:
						case VC.codeValue_312:
							customRequiredFields.add(VC.DAMAGED_UNITS);
							customRequiredFields.remove(VC.DESTROYED_UNITS);
							break;
						}
						break;
					}
					customRequiredFields.add(tmpObject.getVal(VC.FIELD_NAME).toString());
					addCustomRequiredFields = true;
					groupPath = "damaged_destroyed_units";
					ignoreTitle = true;
				} else if (assetClaimLocationInfoSectionLabelCodes.contains(tmpObject.getVal(VC.LABEL_CODE))) {
					if (tmpObject.getVal(VC.ISNULL).equals(false)) {
						customRequiredFields.add(tmpObject.getVal(VC.FIELD_NAME).toString());
						customRequiredFields.add(VC.LOCATION);
						addCustomRequiredFields = true;
					}
					if (tmpObject.getVal(VC.LABEL_CODE).equals("asset_claim.location")
							&& tmpObject.getVal(VC.ISNULL).equals(true)) {
						customRequiredFields.add(tmpObject.getVal(VC.FIELD_NAME).toString());
						addCustomRequiredFields = true;
					}
					groupPath = "asset_claim_location_info";
					ignoreTitle = true;
				}
			}
			if (groupPath != null) {
				if (groupPath.equals("location.info")
						&& (assetTypeCategory.equals("form") || assetTypeCategory.equals("edit"))) {
					groupPath = "location_edited.info";
				}
				if (jFields != null && jFields.has(groupPath))
					groupValues = (JsonObject) jFields.get(groupPath);
				if ((groupValues != null) && (groupValues.has(VC.PROPERTIES)))
					groupProperties = (JsonObject) groupValues.get(VC.PROPERTIES);
				else {
					groupValues = new JsonObject();
					groupProperties = new JsonObject();
				}
				grouppathfound = true;
				groupValues.addProperty(VC.type, VC.OBJECT);
				if (!ignoreTitle) {
					groupValues.addProperty(VC.TITLE, I18n.getText(locale, groupPath));
				}
				groupProperties.add(tmpField, jLeaf);
				groupValues.add(VC.PROPERTIES, groupProperties);
				if (addCustomRequiredFields) {
					JsonElement element = gson.toJsonTree(customRequiredFields, new TypeToken<List<String>>() {
					}.getType());
					if (element.isJsonArray()) {
						groupValues.add(VC.REQUIRED, element);
					}
				}
			}
		}
		if (jFields != null)
			if (grouppathfound)
				jFields.add(groupPath, groupValues);
			else
				jFields.add(tmpField, jLeaf);
		return jFields;
	}

	private JsonObject prepareFormJsonDependentDropDown(DbDataObject tmpFiled, JsonObject jDependencies,
			JsonObject beforeFields, SvReader svr) {

		JsonObject jsonreactGUI = null;
		DbSearchExpression expr = new DbSearchExpression();
		ArrayList<Object> listIDs = new ArrayList<>();
		ArrayList<String> listNames = new ArrayList<>();
		Gson gson = new Gson();
		String idSetFiels = VC.EMPTY_STRING;

		jsonreactGUI = getReactGuiDataByField(tmpFiled);
		if (jsonreactGUI != null && jsonreactGUI.has(VC.IDTABLE) && jsonreactGUI.has(VC.IDGETFIELD)
				&& jsonreactGUI.has(VC.IDDEPENDENTFIELD) && jsonreactGUI.has(VC.IDGROUPFIELD)) {
			DbDataObject tableObject = SvCore.getDbtByName(jsonreactGUI.get(VC.IDTABLE).getAsString());
			// TODO replace try catch with joson.has
			try {
				DbSearchCriterion critU = new DbSearchCriterion(jsonreactGUI.get("idfield").getAsString(),
						DbCompareOperand.EQUAL, jsonreactGUI.get("idvalue").getAsString());
				expr.addDbSearchItem(critU);
			} catch (Exception e) {
				expr = null;
			}
			DbDataArray vData = null;
			try {
				vData = svr.getObjects(expr, tableObject.getObjectId(), null, 0, 0);
			} catch (SvException e) {
			}
			if (jsonreactGUI.has(VC.IDSETFIELD)) {
				idSetFiels = jsonreactGUI.get(VC.IDSETFIELD).getAsString();
			}
			JsonArray oneof = new JsonArray();
			JsonObject anyof = new JsonObject();
			JsonObject anyObj = null;
			JsonObject root = null;
			JsonObject rootKey = null;
			JsonObject dependentObj = null;
			String enumName = VC.EMPTY_STRING;
			if (vData != null && !vData.isEmpty()) {
				String[] groupColumn = new String[1];
				groupColumn[0] = jsonreactGUI.get(VC.IDGROUPFIELD).getAsString();
				HashMap<String, DbDataArray> groupItem = vData.groupItemsByColumn(groupColumn);
				for (Entry<String, DbDataArray> entry : groupItem.entrySet()) {
					listIDs = new ArrayList<>();
					listNames = new ArrayList<>();
					anyObj = new JsonObject();
					root = new JsonObject();
					rootKey = new JsonObject();

					if (beforeFields.has(jsonreactGUI.get(VC.IDDEPENDENTFIELD).getAsString())) {
						JsonObject denendentField = beforeFields
								.get(jsonreactGUI.get(VC.IDDEPENDENTFIELD).getAsString()).getAsJsonObject();
						switch (denendentField.get(VC.type).getAsString()) {
						case "integer":
						case "number":
							rootKey.addProperty("const", Long.valueOf(entry.getKey()));
							break;
						default:
							rootKey.addProperty("const", entry.getKey());

						}
					} else {
						rootKey.addProperty("const", entry.getKey());
					}
					for (DbDataObject item : entry.getValue().getItems()) {
						dependentObj = new JsonObject();
						dependentObj = addFieldTypeToJsonObject(tmpFiled, dependentObj, true);
						dependentObj.addProperty(VC.TITLE,
								I18n.getText(getLocaleId(svr), tmpFiled.getVal(VC.LABEL_CODE).toString()));
						if (idSetFiels.equals(VC.EMPTY_STRING)) {
							listIDs.add(item.getObjectId());
							listNames.add(I18n.getText(getLocaleId(svr),
									item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString()));
						} else {
							if (jsonreactGUI.get(VC.IDGETFIELD).getAsString().equalsIgnoreCase(VC.LABEL_CODE)) {
								enumName = I18n.getText(getLocaleId(svr),
										item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString());
							} else {
								enumName = item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString();
							}
							if (!listNames.contains(enumName)) {
								listNames.add(enumName);
								switch (dependentObj.get(VC.type).getAsString()) {
								case "integer":
								case "number":
									listIDs.add(Long.valueOf(item.getVal(idSetFiels).toString()));
									break;
								default:
									listIDs.add(item.getVal(idSetFiels).toString());
								}
							}
						}
					}
					anyObj.add(jsonreactGUI.get(VC.IDDEPENDENTFIELD).getAsString(), rootKey);

					JsonElement listIDsJson = gson.toJsonTree(listIDs);

					JsonElement listNamesJson = gson.toJsonTree(listNames);

					String tmpLeaf = dependentObj.toString();
					tmpLeaf = tmpLeaf.substring(0, tmpLeaf.length() - 1) + ",\"enum\":" + listIDsJson.toString()
							+ ",\"enumNames\":" + listNamesJson.toString() + '}';
					dependentObj = gson.fromJson(tmpLeaf, JsonObject.class);

					anyObj.add(tmpFiled.getVal(VC.FIELD_NAME).toString(), dependentObj);

					root.add("properties", anyObj);

					oneof.add(root);
				}
				anyof.add("oneOf", oneof);
				jDependencies.add(jsonreactGUI.get(VC.IDDEPENDENTFIELD).getAsString(), anyof);
			}

		}
		return jDependencies;
	}

	private JsonObject prepareFormJsonCodeList1(DbDataObject tmpFiled, JsonObject jsonObj, String type, SvReader svr) {
		// prepare the list from LIST_ID on the field, or from GUI_METADATA
		if (tmpFiled.getVal(VC.CODE_LIST_ID) != null && (long) tmpFiled.getVal(VC.CODE_LIST_ID) > 0)
			return prepareFormJsonCodeListByID(tmpFiled, jsonObj, type, svr);
		else if (tmpFiled.getVal(VC.GUI_METADATA) != null)
			return prepareFormJsonCodeListByMetadata(tmpFiled.getVal(VC.GUI_METADATA).toString(), jsonObj, svr);
		return jsonObj;
	}

	private JsonObject prepareFormJsonCodeListByMetadata(String guiMetadata, JsonObject jsonObj, SvReader svr) {
		JsonObject jsonGUI = null;
		JsonObject jsonreactGUI = null;
		DbSearchExpression expr = new DbSearchExpression();
		ArrayList<Object> listIDs = new ArrayList<>();
		ArrayList<String> listNames = new ArrayList<>();
		Gson gson = new Gson();
		JsonObject jsonObjRet = jsonObj;
		String idSetFiels = VC.EMPTY_STRING;
		String enumName = VC.EMPTY_STRING;
		try {
			jsonGUI = gson.fromJson(guiMetadata, JsonObject.class);
		} catch (Exception e) {
		}
		if (jsonGUI != null && jsonGUI.has(VC.REACT))
			jsonreactGUI = (JsonObject) jsonGUI.get(VC.REACT);
		if ((jsonreactGUI != null) && (jsonreactGUI.has(VC.IDTABLE)) && (jsonreactGUI.has(VC.IDGETFIELD))) {
			DbDataObject tableObject = SvCore.getDbtByName(jsonreactGUI.get(VC.IDTABLE).getAsString());
			// TODO replace try catch with joson.has
			try {
				DbSearchCriterion critU = new DbSearchCriterion(jsonreactGUI.get("idfield").getAsString(),
						DbCompareOperand.EQUAL, jsonreactGUI.get("idvalue").getAsString());
				expr.addDbSearchItem(critU);
			} catch (Exception e) {
				expr = null;
			}
			DbDataArray vData = null;
			try {
				vData = svr.getObjects(expr, tableObject.getObjectId(), null, 0, 0);
			} catch (SvException e) {
			}
			if (jsonreactGUI.has(VC.IDSETFIELD)) {
				idSetFiels = jsonreactGUI.get(VC.IDSETFIELD).getAsString();
			}
			if (vData != null && !vData.getItems().isEmpty()) {
				for (DbDataObject item : vData.getItems()) {
					if (idSetFiels.equals(VC.EMPTY_STRING)) {
						listIDs.add(item.getObjectId());
						listNames.add(I18n.getText(getLocaleId(svr),
								item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString()));
					} else {
						if (jsonreactGUI.get(VC.IDGETFIELD).getAsString().equalsIgnoreCase(VC.LABEL_CODE)) {
							enumName = I18n.getText(getLocaleId(svr),
									item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString());
						} else {
							enumName = item.getVal(jsonreactGUI.get(VC.IDGETFIELD).getAsString()).toString();
						}
						if (!listNames.contains(enumName)) {
							listNames.add(enumName);
							switch (jsonObj.get(VC.type).getAsString()) {
							case "integer":
							case "number":
								listIDs.add(Long.valueOf(item.getVal(idSetFiels).toString()));
								break;
							default:
								listIDs.add(item.getVal(idSetFiels).toString());
							}
						}
					}
				}
				JsonArray arrLongJson = new JsonArray();
				JsonElement listIDsJson = gson.toJsonTree(listIDs);
				arrLongJson.add(listIDsJson);

				// JsonArray arrStrJson = new JsonArray();
				JsonElement listNamesJson = gson.toJsonTree(listNames);
				// arrStrJson.add(listNamesJson);
				// JSONArray arrLongJson = new JSONArray(listIDs);
				// JSONArray arrStrJson = new JSONArray(listNames);
				String tmpLeaf = jsonObj.toString();
				tmpLeaf = tmpLeaf.substring(0, tmpLeaf.length() - 1) + ",\"enum\":" + listIDsJson.toString()
						+ ",\"enumNames\":" + listNamesJson.toString() + '}';
				jsonObjRet = gson.fromJson(tmpLeaf, JsonObject.class);
			}
		}
		return jsonObjRet;
	}

	@SuppressWarnings("rawtypes")
	private JsonObject prepareFormJsonCodeListByID(DbDataObject tmpField, JsonObject jsonObj, String type,
			SvReader svr) {
		Long plistCodeId = (Long) tmpField.getVal(VC.CODE_LIST_ID);
		String fieldType = tmpField.getVal(VC.FIELD_TYPE).toString();
		ArrayList<Long> listIDNumber = new ArrayList<>();
		ArrayList<String> listIDString = new ArrayList<>();
		ArrayList<String> listNames = new ArrayList<>();
		ArrayList<Boolean> listBoolean = new ArrayList<>();
		ArrayList<String> sortList = new ArrayList<>();
		JsonArray arrNames = new JsonArray();
		Gson gson = new Gson();
		CodeList cl = null;
		JsonObject jsonObjRet = jsonObj;
		HashMap<String, String> listMap = null;
		try {
			cl = new CodeList(svr);
			listMap = cl.getCodeList(getLocaleId(svr), plistCodeId, true);
			Iterator<Entry<String, String>> it = listMap.entrySet().iterator();
			while (it.hasNext()) {
				HashMap.Entry pair = it.next();
				if (!Objects.isNull(type)) {
					if (type.equals(pair.getKey().toString())) {
						sortList.add(pair.getValue().toString());
					}
				} else {
					sortList.add(pair.getValue().toString());
				}

			}
			// do not sort these types of dropdowns they will stay sorted by
			// sort order
			if (!tmpField.getVal(VC.LABEL_CODE).toString().toLowerCase().contains(".month_milk")
					&& !tmpField.getVal(VC.LABEL_CODE).toString().toLowerCase().contains(".month_laying_hens"))
				Collections.sort(sortList);
		} catch (SvException e) {
		} finally {
			if (cl != null)
				cl.release();
		}
		if (listMap != null && listMap.size() > 0) { // 04.09.2017
			Iterator<Entry<String, String>> it = listMap.entrySet().iterator();
			for (String temp : sortList) {
				it = listMap.entrySet().iterator();
				while (it.hasNext()) {
					Entry<String, String> pair = it.next();
					if (temp.equalsIgnoreCase(pair.getValue())) {
						it.remove();
						if ("true".equalsIgnoreCase(pair.getKey())) {
							listBoolean.add(true);
						} else if ("false".equalsIgnoreCase(pair.getKey())) {

							listBoolean.add(false);

						} else
							try {
								if (fieldType.equals(VC.NUMERIC)) {
									listIDNumber.add(Long.parseLong(pair.getKey()));
								} else if (fieldType.equals(VC.NVARCHAR)) {
									listIDString.add(pair.getKey());
								}
							} catch (Exception ex) {
								listIDString.add(pair.getKey());
							}
						listNames.add(pair.getValue());
					}
				}
			}
			JsonElement listValueJson = null;
			if (!listNames.isEmpty()) {
				arrNames = new JsonArray();
				JsonElement listNamesJson = gson.toJsonTree(listNames);
				arrNames.add(listNamesJson);
				if (!listBoolean.isEmpty()) {
					// arrJson = new JsonArray();
					listValueJson = gson.toJsonTree(listBoolean);

				}
				if (!listIDNumber.isEmpty())
					// arrJson = new JsonArray();
					listValueJson = gson.toJsonTree(listIDNumber);

				if (!listIDString.isEmpty())
					// arrJson = new JsonArray();
					listValueJson = gson.toJsonTree(listIDString);

				if (listValueJson != null) {
					String tmpLeaf = jsonObj.toString();
					tmpLeaf = tmpLeaf.substring(0, tmpLeaf.length() - 1) + ",\"enum\":" + listValueJson.toString()
							+ ",\"enumNames\":" + listNamesJson.toString() + '}';
					jsonObjRet = gson.fromJson(tmpLeaf, JsonObject.class);
				}
			}
		}

		return jsonObjRet;
	}

	private JsonObject addFieldTypeToJsonObject(DbDataObject fieldType, JsonObject jLeaf, Boolean isTable) {
		// if numeric field is part of table, we have to check the scale, so we
		// know if its integer or float, and if its form, we set to float all
		// the time
		Gson gson = new Gson();
		JsonObject jsonreactGUI = null;
		JsonObject guiMetadata = null;
		switch (fieldType.getVal(VC.FIELD_TYPE).toString()) {
		case VC.NVARCHAR:
		case "TEXT":
			jLeaf.addProperty(VC.type, VC.STRING);
			break;
		case VC.NUMERIC:
			if (!isTable) {
				Long fieldScale = getFieldScaleFromGuiMetaData(fieldType);
				if (fieldScale != null && fieldScale.compareTo(0L) > 0) {
					jLeaf.addProperty(VC.type, "number");
				} else {
					jLeaf.addProperty(VC.type, "integer"); // will always be
															// whole number
				}
			} else {
				Long tmpL = (Long) fieldType.getVal(VC.FIELD_SCALE);
				if (tmpL != null && tmpL > 0) {
					jLeaf.addProperty(VC.type, "number");
				} else {
					jLeaf.addProperty(VC.type, "integer");
				}
			}
			break;
		case VC.DATE:
			jLeaf.addProperty(VC.type, VC.STRING);
			jLeaf.addProperty("format", "date");
			jLeaf.addProperty("datetype", "shortdate");
			break;
		case VC.TIMESTAMP:
		case VC.DATETIME:
			jLeaf.addProperty(VC.type, VC.STRING);
			jLeaf.addProperty("format", "date-time");
			jLeaf.addProperty("datetype", "longdate");
			break;
		case VC.BOOLEAN:
			jLeaf.addProperty(VC.type, "boolean");
			break;
		default:
		}
		try {
			if (fieldType.getVal(VC.GUI_METADATA) != null)
				guiMetadata = gson.fromJson(fieldType.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
		} catch (Exception e) {
		}
		if (guiMetadata != null && guiMetadata.has(VC.REACT)) {
			jsonreactGUI = (JsonObject) guiMetadata.get(VC.REACT);
		}
		if (jsonreactGUI != null && jsonreactGUI.has("default"))
			switch (fieldType.getVal(VC.FIELD_TYPE).toString()) {
			case VC.NUMERIC:
				if (!isTable) {
					jLeaf.addProperty("default", jsonreactGUI.get("default").getAsNumber());
				} else {
					Long tmpL = (Long) fieldType.getVal(VC.FIELD_SCALE);
					if (tmpL != null && tmpL > 0) {
						jLeaf.addProperty("default", jsonreactGUI.get("default").getAsNumber());
					} else {
						jLeaf.addProperty("default", jsonreactGUI.get("default").getAsInt());
					}
				}
				break;
			case VC.NVARCHAR:
			case VC.DATE:
			case VC.TIMESTAMP:
			case VC.DATETIME:
				jLeaf.addProperty("default", jsonreactGUI.get("default").getAsString());
				break;
			case VC.BOOLEAN:
				jLeaf.addProperty("default", jsonreactGUI.get("default").getAsBoolean());
				break;
			default:
				jLeaf.addProperty("default", jsonreactGUI.get("default").getAsString());
			}
		return jLeaf;
	}

	/**
	 * procedure to add value to JsonObject one field value from record from table,
	 * this will not process svarog repo fields
	 * 
	 * @param jsonData     JsonObject object in which we want to save the data
	 * @param recordObject DbDataObject object from which we read the data
	 * @param tmpField     DbDataObject object from SVAROG_FIELDS that will describe
	 *                     the field that we try to save
	 * 
	 * @return JSON String with data from oData Object
	 */
	private JsonObject addValueToJsonObject1(JsonObject jsonData, DbDataObject recordObject, DbDataObject tmpField) {
		/*
		 * as input we get empty or json with some filled fields (svarog core) then we
		 * save that object for future use ,and we try to process only the field that is
		 * specified with tmpField. New added feature is split the table into sub-parts
		 * and add fields to groups , so if this field is first in its group it will
		 * create the group and be added as group to the "object saved for future use",
		 * if its not part of the group it will be added in the root of the json
		 */
		JsonObject saveData = jsonData;
		JsonObject jsonDataForWork = jsonData;
		String fieldName = tmpField.getVal(VC.FIELD_NAME).toString();
		String tmpFieldName = fieldName;
		if (fieldName.contains(".")) {
			fieldName = fieldName.split("\\.")[1];
		}
		Long scale = (Long) tmpField.getVal(VC.FIELD_SCALE);
		String fieldType = tmpField.getVal(VC.FIELD_TYPE).toString();
		String pathString = "";
		try {
			Gson gson = new Gson();
			JsonObject guiMetadata = gson.fromJson(tmpField.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
			JsonObject jsonreactGUI = (JsonObject) guiMetadata.get(VC.REACT);
			if (tmpField.getVal(VC.LABEL_CODE).equals("cld_basic.damaged_units")
					|| tmpField.getVal(VC.LABEL_CODE).equals("cld_basic.destroyed_units")) {
				pathString = "damaged_destroyed_units";
			} else if (tmpField.getVal(VC.LABEL_CODE).equals("asset_claim.location")
					|| tmpField.getVal(VC.LABEL_CODE).equals("asset_claim.cadastral_munic")
					|| tmpField.getVal(VC.LABEL_CODE).equals("asset_claim.cadastral_division")
					|| tmpField.getVal(VC.LABEL_CODE).equals("asset_claim.cadastral_parcel")
					|| tmpField.getVal(VC.LABEL_CODE).equals("asset_claim.latitude")
					|| tmpField.getVal(VC.LABEL_CODE).equals("asset_claim.longitude")) {
				pathString = "asset_claim_location_info";
			} else {
				pathString = jsonreactGUI.get(VC.GROUPPATH).getAsString();
			}
			if (pathString.equals("location.info")) {
				pathString = "location_edited.info";
			}
			jsonDataForWork = (JsonObject) saveData.get(pathString);
			if (jsonDataForWork == null)
				jsonDataForWork = new JsonObject();
		} catch (Exception e) {
			pathString = "";
		}
		if (jsonDataForWork != null)
			try {
				if (recordObject.getVal(fieldName) != null) {
					switch (fieldType) {
					case VC.NVARCHAR:
					case "TEXT":
						if (recordObject.getVal(fieldName) != null)
							jsonDataForWork.addProperty(tmpFieldName, recordObject.getVal(fieldName).toString());
						break;
					case VC.NUMERIC:
						if (scale == null || scale <= 0) {
							Long tmpL = Long.valueOf(recordObject.getVal(fieldName).toString());
							if (tmpL != null)
								jsonDataForWork.addProperty(tmpFieldName, tmpL);
						} else {
							Double tmpD = Double.valueOf(recordObject.getVal(fieldName).toString());
							if (tmpD != null)
								jsonDataForWork.addProperty(tmpFieldName, tmpD);
						}
						break;
					case VC.BOOLEAN:
						Boolean tmpB = (Boolean) recordObject.getVal(fieldName);
						if (tmpB != null)
							jsonDataForWork.addProperty(tmpFieldName, tmpB);
						break;
					case VC.DATE: // short date
						DateTime tmpDsh = null;
						if (recordObject.getVal(fieldName) != null) {
							tmpDsh = new DateTime(recordObject.getVal(fieldName));
						}

						if (tmpDsh != null) {
							int monthInt = tmpDsh.monthOfYear().get();
							int dayInt = tmpDsh.dayOfMonth().get();
							String monthStr = ((monthInt < 10) ? "0" : "") + String.valueOf(monthInt);
							String dayStr = ((dayInt < 10) ? "0" : "") + String.valueOf(dayInt);
							jsonDataForWork.addProperty(tmpFieldName,
									tmpDsh.year().get() + "-" + monthStr + "-" + dayStr);
						}
						break;
					case VC.TIMESTAMP:
					case VC.DATETIME: // long date with time
						DateTime tmpDl = (DateTime) recordObject.getVal(fieldName);
						if (tmpDl != null)
							jsonDataForWork.addProperty(tmpFieldName, tmpDl.toString());
						break;
					default:
					}
				}
			} catch (Exception e) {
			}
		if (pathString != "" && saveData != null) {
			saveData.add(pathString, jsonDataForWork);
			jsonDataForWork = saveData;
		}
		return jsonDataForWork;
	}

	@Path("/switchSessionLocale/{sessionId}/{localeId}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response switchSessionLocale(@PathParam("sessionId") String sessionId,
			@PathParam("localeId") String localeId, @Context HttpServletRequest httpRequest) {
		String resultMsgLbl = "switchUserLocale.sessionMissingError";
		if (!sessionId.equals("undefined")) {
			try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
				svw.dbSetAutoCommit(false);
				DbDataObject dboUser = SvReader.getUserBySession(sessionId);
				if (dboUser != null) {
					ReentrantLock lock = null;
					try {
						lock = SvLock.getLock(String.valueOf(dboUser.getObjectId()), false, 0);
						if (lock == null) {
							throw (new SvException(VC.objectUsedByOtherSession, svr.getInstanceUser()));
						}
						DbDataObject userLocale = svr.getUserLocale(dboUser);
						if ((userLocale.getVal(VC.LOCALE_ID) == null) || (userLocale.getVal(VC.LOCALE_ID) != null
								&& !userLocale.getVal(VC.LOCALE_ID).equals(localeId))) {
							svw.setUserLocale(String.valueOf(dboUser.getVal(VC.USER_NAME)), localeId);
							svw.dbCommit();
							dboUser.setVal(VC.LOCALE, localeId);
							dboUser.setIsDirty(true);
							// force cache
							userLocale = svr.getUserLocale(dboUser);
							resultMsgLbl = "switchUserLocale.success";
						} else {
							resultMsgLbl = "switchUserLocale.localePerUserAlredySet";
						}
					} finally {
						if (lock != null && dboUser != null) {
							SvLock.releaseLock(String.valueOf(dboUser.getObjectId()), lock);
						}
					}
				}

			} catch (SvException e) {
				resultMsgLbl = e.getLabelCode();
				log4j.error("Error in switching user locale: " + e.getFormattedMessage(), e);
			}
		}
		return Response.status(200).entity(I18n.getText(resultMsgLbl)).build();
	}

	/**
	 * WS that fetches all the menu items
	 * 
	 * @param sessionId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getModuleMenuItems/{sessionId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getModuleMenuItems(@PathParam("sessionId") String sessionId,
			@Context HttpServletRequest httpRequest) {
		SvReader svr = null;
		BundleInfo bd = null;
		JsonObject jsoResult = new JsonObject();
		try {
			svr = new SvReader(sessionId);
			bd = new BundleInfo();
			jsoResult = bd.getMenu(null, svr);
		} catch (Exception e) {
			log4j.error(e.getMessage(), e);
		} finally {
			if (svr != null) {
				svr.release();
			}
		}
		return Response.status(200).entity(jsoResult).build();
	}

	@Path("/login")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("text/html;charset=utf-8")
	public Response doLogin(MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest)
			throws SvException {
		String username = VC.EMPTY_STRING;
		String password = VC.EMPTY_STRING;
		JsonObject jso = new JsonObject();
		if (formVals != null) {
			for (Entry<String, List<String>> entry : formVals.entrySet()) {
				if (entry.getKey() != null && !entry.getKey().isEmpty()) {
					String key = entry.getKey();
					JsonObject jobj = new JsonObject();
					Gson gs = new Gson();
					jobj = gs.fromJson(key, JsonObject.class);
					if (jobj.get(VC.username) != null)
						username = jobj.get(VC.username).getAsString();
					if (jobj.get(VC.password) != null)
						password = jobj.get(VC.password).getAsString();
				}
			}
			jso = doLogin(username, password);
		}
		return Response.status(200).entity(jso.toString()).build();
	}

	public JsonObject doLogin(String username, String password) {
		JsonObject jbo = null;
		BusinessLogicWS blws = new BusinessLogicWS();
		try {
			jbo = blws.loginUser(username, password);
		} catch (SvException e) {
			ResponseHandler jrh = new ResponseHandler();
			if (e.getLabelCode().equals(VC.system_error_db_conn_err)) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.system_error_db_conn_err),
						I18n.getText(VC.system_error_db_conn_err), new JsonObject());
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(e.getLabelCode()), I18n.getText(e.getLabelCode()),
						new JsonObject());
			}
			jbo = jrh.getAll();
		}
		return jbo;
	}

	/**
	 * WS that fetches all the cards for a logged in user
	 * 
	 * @param token
	 * @param httpRequest
	 * @return
	 */
	@Path("/getConfigModuleCardsEntry/{token}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response getConfigModuleCardsEntry(@PathParam("token") String token,
			@Context HttpServletRequest httpRequest) {
		JsonArray jso;
		ResponseHandler jrh = new ResponseHandler();
		try {
			jso = getConfigModules(token);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.load_plugins), I18n.getText(VC.load_plugins), jso);
		} catch (SvException e) {
			if (e.getLabelCode().equals(VC.error_invalid_session)) {
				log4j.error(e.getFormattedMessage());
				jrh.create(MessageType.ERROR, VC.error_invalid_session, I18n.getText(VC.error_invalid_session),
						new JsonObject());
			} else {
				log4j.error(e.getFormattedMessage(), e);
				jrh.create(MessageType.ERROR, I18n.getText(VC.load_plugins), e.getFormattedMessage(), new JsonObject());
			}
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that fetches all the cards per user
	 * 
	 * @param sessionId
	 * @return
	 */
	@Path("/getConfigModuleCardsPerUserGroup/{sessionId}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response getConfigModuleCardsPerUserGroup(@PathParam("sessionId") String sessionId) {
		UserManager um = new UserManager();
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = new JsonArray();
		try (SvReader svr = new SvReader(sessionId);) {
			DbDataArray arrUserGroups = svr.getUserGroups();
			List<String> cardsPerUserGroup = um.displayModuleCardsPerUserGroup(arrUserGroups);
			for (String str : cardsPerUserGroup) {
				jArray.add(str);
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.load_plugins), I18n.getText(VC.load_plugins), jArray);
		} catch (Exception e) {
			log4j.error("getConfigModuleCardsPerUserGroup:" + e.getMessage(), e);
			return handleException(e, jrh, VC.error_invalid_session);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	public JsonArray getConfigModules(String token) throws SvException {
		SvPerunManager spm = null;
		SvReader svr = null;
		JsonArray jArray = new JsonArray();
		Boolean accessCard = true;
		try {
			Gson gson = new Gson();
			svr = new SvReader(token);
			spm = new SvPerunManager(token);

			if (svr.isAdmin()) {
				DbDataObject userDbo = SvCore.getUserBySession(token);
				if (userDbo.getVal(VC.USER_NAME).equals("ADMIN")) {
					accessCard = true;
				} else {
					accessCard = false;
				}
			}

			if (accessCard) {
				JsonObject jObj = new JsonObject();
				for (Entry<String, SvPerunInstance> plugins : spm.getPerunPlugins()) {
					SvPerunInstance dbocard = plugins.getValue();
					jObj = new JsonObject();
					jObj.addProperty(VC.id, dbocard.getPlugin().getContextName());
					jObj.addProperty(VC.title, I18n.getText(dbocard.getLabelCode()));
					jObj.addProperty(VC.text, I18n.getLongText(dbocard.getLabelCode()));

					if (dbocard.getImgPath() != null) {
						jObj.addProperty(VC.imgPath, dbocard.getImgPath());
					} else {
						jObj.addProperty(VC.imgPath, "/perun/assets/img/login/afpzrr_trans_grey.png");
					}
					List<String> deps = dbocard.getPlugin().dependencies();
					if (deps != null) {
						jObj.addProperty(VC.deps, gson.toJson(deps));
					}
					jObj.addProperty(VC.js, dbocard.getJsPath());
					jArray.add(jObj);
				}
			} else {
				log4j.error(
						"the user is in administrators group, but it is not an admin therefor he doesn't have an access to card menu");
			}
		} catch (SvException e) {
			log4j.error(e.getMessage());
		} finally {
			if (svr != null) {
				svr.release();
				svr.close();
			}
			if (spm != null) {
				spm.release();
				spm.close();
			}
		}
		return jArray;
	}

	/**
	 * WS that fetches all user groups that a user is linked with
	 * 
	 * @param sessionId
	 * @return
	 */
	@Path("/getAllLinkedUserGroupsPerUser/{sessionId}")
	@GET
	@Produces("application/json")
	public Response getAllLinkedUserGroupsPerUser(@PathParam("sessionId") String sessionId) {
		ResponseHandler jrh = new ResponseHandler();
		JsonObject jobj = new JsonObject();
		JsonArray jarr = new JsonArray();
		try (SvReader svr = new SvReader(sessionId);) {
			DbDataArray arrUserGroups = svr.getUserGroups();

			for (DbDataObject dbo : arrUserGroups.getItems()) {
				jobj = dbo.toSimpleJson().getAsJsonObject();
				jarr.add(jobj);
			}

			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_user_groups),
					I18n.getText(VC.dala_success_get_user_groups), jarr);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_user_groups);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that checks if a user is linked with ADMIN group
	 * 
	 * @param sessionId
	 * @return
	 */
	@Path("/checkIfUserHasAdmGroup/{sessionId}")
	@GET
	@Produces("application/json")
	public Response checkIfUserHasAdmGroup(@PathParam("sessionId") String sessionId) {
		ResponseHandler jrh = new ResponseHandler();
		String result = "false";
		DbDataObject userObj;
		DbReader rdr = null;
		JsonObject jobj = new JsonObject();
		JsonArray jarr = new JsonArray();
		try (SvReader svr = new SvReader(sessionId);) {
			userObj = SvReader.getUserBySession(sessionId);
			rdr = new DbReader();
			if (userObj != null && userObj.getObjectId() != 0L && userObj.getVal(VC.USER_NAME) != null
					&& rdr.checkIfUserHasAdmGroup(userObj, svr)) {
				result = "true";
			}
			jobj.addProperty(VC.ADMINISTRATORS, result);
			jarr.add(jobj);

			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_is_administrator),
					I18n.getText(VC.dala_success_get_is_administrator), jarr);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_is_administrator);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/registerEntity/{sessionId}/{object_id}/{type}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerEntity(@PathParam("sessionId") String sessionId, @PathParam("object_id") Long object_id,
			@PathParam("type") String type, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		List<String> errors = new ArrayList<>();
		String locale = VC.EMPTY_STRING;
		if (object_id == 0) {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_add_new_entity),
					I18n.getText(VC.dala_success_add_new_entity), new JsonObject());
		} else {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_edit), I18n.getText(VC.dala_success_edit),
					new JsonObject());
		}
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			locale = getLocaleId(svr);
			if (type.equals(VC.legal) || type.equals(VC.physical)) {
				Entity entity = new Entity();
				switch (type) {
				case VC.legal:
					Entity.setValue(entity, VC.ENTITY_TYPE, VC.codeValue_2);
					break;
				case VC.physical:
					Entity.setValue(entity, VC.ENTITY_TYPE, VC.codeValue_1);
					break;
				default:
					break;
				}

				if (formVals != null) {
					for (Entry<String, List<String>> entry : formVals.entrySet()) {
						if (entry.getKey() != null && !entry.getKey().isEmpty()) {
							Entity.setValue(entity, entry.getKey(), entry.getValue().get(0));
						}
					}
					errors = new Entity().saveObject(object_id, entity, locale, svr, svw);
				}
				if (!errors.isEmpty()) {
					jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_entity), errors.toString(),
							new JsonObject());
				}
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_entity),
						I18n.getText(VC.dala_error_invalid_entity_type), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_entity);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/invalidateEntities/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response invalidateEntities(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		DbReader dbr = new DbReader();
		ResponseHandler jrh = new ResponseHandler();
		Long typeId = 0L;
		DbDataObject dboEntity = null;
		DbDataObject dbo = null;
		List<Long> ids = null;
		DbDataObject dboUser = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			typeId = SvReader.getTypeIdByName(VC.ENTITY);
			dboUser = svr.getInstanceUser();
			dboEntity = SvReader.getDbt(typeId);
			dbo = new DbDataObject();
			ids = new ArrayList<>();
			if (dbr.checkIfCurrentUserHasActionPermission(dboUser, "custom.remove_entity", svr)) {
				if (formVals != null) {
					for (Entry<String, List<String>> entry : formVals.entrySet()) {
						if (entry.getKey() != null && !entry.getKey().isEmpty()) {
							if (entry.getKey().contains("objectId")) {
								String all = entry.getValue().get(0);
								String[] all_ids = all.split(",");
								for (String obj_id : all_ids) {
									ids.add(Long.valueOf(obj_id));
								}
							}
						}
					}
					for (Long objId : ids) {
						dbo = svr.getObjectById(objId, dboEntity, null);
						if (dbr.checkIfEntityIsLinkedToDisasterClaim(dbo, svr)) {
							jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_entity_is_linked),
									I18n.getText(VC.dala_error_entity_is_linked), new JsonObject());
						} else {
							svw.deleteObject(dbo);
							jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_invalidate_entities),
									I18n.getText(VC.dala_success_invalidate_entities), new JsonObject());
						}
					}
				}
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.error_user_not_authorized),
						I18n.getText(VC.error_user_not_authorized), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_invalidate_entities);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that registers new ASSET TYPE object
	 * 
	 * @param sessionId
	 * @param object_id
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/registerAssetType/{sessionId}/{object_id}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerAssetType(@PathParam("sessionId") String sessionId, @PathParam("object_id") Long object_id,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		List<String> errors = new ArrayList<>();
		if (object_id == 0) {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_add_new_asset_type),
					I18n.getText(VC.dala_success_add_new_asset_type), new JsonObject());
		} else {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_edit), I18n.getText(VC.dala_success_edit),
					new JsonObject());
		}
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			locale = getLocaleId(svr);
			AssetType asset = new AssetType();
			if (formVals.containsKey(VC.EXPECTED_YIELD) && formVals.containsKey(VC.ESTIMATED_PRICE)) {
				float stdIncomePerUnit = Float.parseFloat(formVals.get(VC.EXPECTED_YIELD).get(0))
						* Float.parseFloat(formVals.get(VC.ESTIMATED_PRICE).get(0));
				formVals.add(VC.STD_INCOME_PER_UNIT, String.valueOf(stdIncomePerUnit));
			}
			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						AssetType.setValue(asset, entry.getKey(), entry.getValue().get(0));
					}
				}
				errors = new AssetType().saveObject(object_id, asset, locale, svr, svw);
			}
			if (!errors.isEmpty()) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_asset_type), errors.toString(),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_asset_type);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * 
	 * WS that invalidates assetTypes that have no associated asset claims
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/invalidateAssetType/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response invalidateAssetType(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		Long TypeId = 0L;
		DbDataObject dbo = null;
		DbDataObject dboUser = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			dbo = new DbDataObject();
			Boolean proceed = true;
			TypeId = SvReader.getTypeIdByName(VC.ASSET_TYPE);
			dboUser = svr.getInstanceUser();
			DbDataObject assetClaim = null;
			if (dbr.checkIfCurrentUserHasActionPermission(dboUser, "custom.remove_item", svr)) {
				if (formVals != null && formVals.containsKey("objectId")) {
					String all = formVals.get("objectId").get(0);
					String[] all_ids = all.split(",");
					for (String obj_id : all_ids) {
						assetClaim = dbr.searchDbObjectBySingleFilter(SvReader.getTypeIdByName(VC.ASSET_CLAIM),
								VC.ASSET_TYPE_ID, Long.valueOf(obj_id), svr);
						if (assetClaim != null) {
							proceed = false;
						} else {
							dbo = svr.getObjectById(Long.valueOf(obj_id), SvReader.getDbt(TypeId), null);
							svw.deleteObject(dbo);
						}
					}
				}
				if (proceed) {
					jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_invalidate_asset_type),
							I18n.getText(VC.dala_success_invalidate_asset_type), new JsonObject());
				} else {
					jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_invalidate_asset_type),
							I18n.getText(VC.dala_error_invalidate_asset_type), new JsonObject());
				}
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.error_user_not_authorized),
						I18n.getText(VC.error_user_not_authorized), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_invalidate_asset_type);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that register new ASSET CLAIM object
	 * 
	 * @param sessionId
	 * @param parent_id
	 * @param object_id
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/registerAssetClaim/{sessionId}/{parent_id}/{object_id}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerAssetClaim(@PathParam("sessionId") String sessionId, @PathParam("parent_id") Long parent_id,
			@PathParam("object_id") Long object_id, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		List<String> errors = new ArrayList<>();
		if (object_id == 0) {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_add_new_asset_claim),
					I18n.getText(VC.dala_success_add_new_asset_claim), new JsonObject());
		} else {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_edit), I18n.getText(VC.dala_success_edit),
					new JsonObject());
		}
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			AssetClaim assetclaim = new AssetClaim();
			String locale = getLocaleId(svr);
			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						AssetClaim.setValue(assetclaim, entry.getKey(), entry.getValue().get(0));
					}
				}
				errors = new AssetClaim().saveObject(parent_id, object_id, assetclaim, locale, svr, svw);
			}
			if (!errors.isEmpty()) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_asset_claim), errors.toString(),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_asset_claim);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that removes ASSET_CLAIM and its dependent objects
	 * 
	 * @param sessionId
	 * @param objectId
	 * @param httpRequest
	 * @return
	 */
	@Path("/invalidateAssetClaim/{sessionId}/{objectId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response invalidateAssetClaim(@PathParam("sessionId") String sessionId, @PathParam("objectId") Long objectId,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		AssetClaim assetClaim = null;
		DbDataObject dboUser = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			dboUser = svr.getInstanceUser();
			if (dbr.checkIfCurrentUserHasActionPermission(dboUser, "custom.remove_asset_claim", svr)) {
				assetClaim = new AssetClaim();
				jrh = assetClaim.invalidateAssetClaim(objectId, jrh, dbr, svr, svw);
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.error_user_not_authorized),
						I18n.getText(VC.error_user_not_authorized), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_invalidate_asset_claim);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Method that executes mandatory pre save checks for the payload data for
	 * creating CLD objects
	 * 
	 * @param formVals
	 * @param errors
	 * @param svr
	 * @throws NumberFormatException
	 * @throws SvException
	 */
	public void executeMandatoryChecksCld(MultivaluedMap<String, String> formVals, Long objectId, List<String> errors,
			SvReader svr) throws NumberFormatException, SvException {
		String localeId = getLocaleId(svr);
		if (formVals.get(VC.YRS_UNTIL_PRODUCTIVE) != null) {
			int yearsuntilProductive = Integer.parseInt(formVals.get(VC.YRS_UNTIL_PRODUCTIVE).get(0));
			if (yearsuntilProductive > 20) {
				errors.add(I18n.getText(localeId, VC.cld_basic_error_yrs_productive_more_than_20));
			}
		}
		if (formVals.get(VC.YRS_UNTIL_RECOVER) != null) {
			int yearsUntilRecover = Integer.parseInt(formVals.get(VC.YRS_UNTIL_RECOVER).get(0));
			if (yearsUntilRecover > 5) {
				errors.add(I18n.getText(localeId, VC.cld_basic_error_yrs_recover_more_than_5));
			}
		}
		/*
		 * if (objectId == 0) { DbDataObject assetClaim =
		 * svr.getObjectById(Long.parseLong(formVals.get(VC.ASSET_CLAIM_ID).get(0)),
		 * SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
		 * formVals.add(VC.C_DAMAGED_UNITS,
		 * assetClaim.getVal(VC.DAMAGED_UNITS).toString());
		 * formVals.add(VC.C_DESTROYED_UNITS,
		 * assetClaim.getVal(VC.DESTROYED_UNITS).toString()); } else { if
		 * (!formVals.containsKey(VC.C_DAMAGED_UNITS)) {
		 * formVals.add(VC.C_DAMAGED_UNITS, formVals.get(VC.DAMAGED_UNITS).get(0)); } if
		 * (!formVals.containsKey(VC.C_DESTROYED_UNITS)) {
		 * formVals.add(VC.C_DESTROYED_UNITS, formVals.get(VC.DESTROYED_UNITS).get(0));
		 * } }
		 */
	}

	/**
	 * WS that creates new CLD basic object and dependant CLD table object
	 * 
	 * @param sessionId
	 * @param object_id
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/registerCld/{sessionId}/{object_id}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerCld(@PathParam("sessionId") String sessionId, @PathParam("object_id") Long object_id,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = new DbReader();
		List<String> errors = new ArrayList<>();
		jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_add_new_cld),
				I18n.getText(VC.dala_success_add_new_cld), new JsonObject());
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			CldBasic cld = new CldBasic();
			boolean isExistingObject = false;
			executeMandatoryChecksCld(formVals, object_id, errors, svr);
			if (formVals != null && errors.isEmpty()) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						CldBasic.setValue(cld, entry.getKey(), entry.getValue().get(0));
					}
				}
				errors = new CldBasic().saveObject(object_id, cld, isExistingObject, dbr, svr, svw);
			}
			if (!errors.isEmpty()) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_cld), errors.toString(),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_cld);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS for registering new DISASTER object
	 * 
	 * @param sessionId
	 * @param object_id
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/registerDisaster/{sessionId}/{object_id}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerDisaster(@PathParam("sessionId") String sessionId, @PathParam("object_id") Long object_id,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		List<String> errors = new ArrayList<>();
		if (object_id == 0) {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_add_new_disaster),
					I18n.getText(VC.dala_success_add_new_disaster), new JsonObject());
		} else {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_edit), I18n.getText(VC.dala_success_edit),
					new JsonObject());
		}
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			Disaster disaster = new Disaster();
			String locale = getLocaleId(svr);
			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						Disaster.setValue(disaster, entry.getKey(), entry.getValue().get(0));
					}
				}
			}
			errors = new Disaster().saveObject(object_id, disaster, locale, svr, svw);
			if (!errors.isEmpty()) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_disaster), errors.toString(),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_disaster);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/invalidateDisaster/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response invalidateDisaster(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		Long TypeId = 0L;
		DbDataObject dboDisaster = null;
		DbDataObject dbo = null;
		DbDataObject dboUser = null;
		List<Long> ids = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			TypeId = SvReader.getTypeIdByName(VC.DISASTER);
			dboUser = svr.getInstanceUser();
			dboDisaster = new DbDataObject();
			dbo = new DbDataObject();
			ids = new ArrayList<>();
			if (dbr.checkIfCurrentUserHasActionPermission(dboUser, "custom.remove_disaster", svr)) {
				if (formVals != null)
					for (Entry<String, List<String>> entry : formVals.entrySet()) {
						if (entry.getKey() != null && !entry.getKey().isEmpty()) {
							if (entry.getKey().contains("objIds")) {
								String all = entry.getValue().get(0);
								String[] all_ids = all.split(",");
								for (String obj_id : all_ids) {
									ids.add(Long.valueOf(obj_id));
								}
							}
						}
					}
				for (Long objId : ids) {
					dboDisaster = SvReader.getDbt(TypeId);
					dbo = svr.getObjectById(objId, dboDisaster, null);
					if (dbr.checkIfDisasterIsAssociatedWithDisasterClaim(objId, svr)) {
						jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_disaster_is_linked),
								I18n.getText(VC.dala_error_disaster_is_linked), new JsonObject());
					} else {
						svw.deleteObject(dbo);
						jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_invalidate_disaster),
								I18n.getText(VC.dala_success_invalidate_disaster), new JsonObject());
					}
				}
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.error_user_not_authorized),
						I18n.getText(VC.error_user_not_authorized), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_invalidate_disaster);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that creates new DISASTER TYPE object
	 * 
	 * @param sessionId
	 * @param object_id
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/registerDisasterClaim/{sessionId}/{object_id}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerDisasterClaim(@PathParam("sessionId") String sessionId,
			@PathParam("object_id") Long object_id, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = new DbReader();
		DbWriter dbw = null;
		String message = VC.EMPTY_STRING;
		boolean responseReady = false;
		JsonObject jobj = new JsonObject();
		List<String> data = new ArrayList<>();
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			locale = getLocaleId(svr);
			dbw = new DbWriter();
			DisasterClaim disasterclaim = new DisasterClaim();
			if (object_id == 0) {
				message = VC.dala_success_add_new_disaster_claim;
			} else {
				message = VC.dala_success_edit;
			}
			if (formVals != null)
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						DisasterClaim.setValue(disasterclaim, entry.getKey(), entry.getValue().get(0));
					}
				}
			data = new DisasterClaim().saveObject(object_id, disasterclaim, locale, dbw, svr, svw);
			if (!data.isEmpty() && data.size() == 1 && data.get(0).toString().matches(".*\\d.*")) {
				DbDataObject dc = dbr.searchDbObjectBySingleFilter(SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
						VC.DISASTER_CLAIM_ID, data.get(0), svr);
				if (!Objects.isNull(dc)) {
					DbDataArray fields = SvCore.getFields(SvReader.getTypeIdByName(VC.DISASTER_CLAIM));
					ArrayList<String> fieldsNames = new ArrayList<String>();
					for (DbDataObject dbo : fields.getItems()) {
						fieldsNames.add(dbo.getVal(VC.FIELD_NAME).toString());
					}
					jobj = dbw.generateTableObject(fieldsNames, dc, svr);
					jobj.addProperty(VC.OBJECT_ID, dc.getObjectId());
					jobj.addProperty(VC.OBJECT_TYPE, dc.getObjectType());
					jrh.create(MessageType.SUCCESS, I18n.getText(message), I18n.getText(message), jobj);
					responseReady = true;
				}
			}
			if (!responseReady) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_disaster_claim), data.toString(),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_disaster_claim);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * 
	 * WS that invalidates disasterCase if user belongs to pdna_administrators
	 * userGroup
	 * 
	 * @param sessionId
	 * @param disasterCaseObjectId
	 * @param httpRequest
	 * @return
	 */
	@Path("/invalidateDisasterCase/{sessionId}/{disasterCaseObjectId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response invalidateDisasterCase(@PathParam("sessionId") String sessionId,
			@PathParam("disasterCaseObjectId") Long disasterCaseObjectId, @Context HttpServletRequest httpRequest) {
		HelperMethods hm = new HelperMethods();
		ResponseHandler jrh = new ResponseHandler();
		DbDataArray assetClaims = new DbDataArray();
		DbDataArray disasterClaims = new DbDataArray();
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			DbDataObject disatsterCaseObjectType = SvReader.getDbt(SvReader.getTypeIdByName(VC.DISASTER_CLAIM));
			DbDataArray arrUserGroups = svr.getUserGroups();
			Boolean isUserPdnaAdmin = hm.checkIfUserBelongsToPdnaAdministratorsUserGroup(arrUserGroups);
			DbDataObject dboDisasterCase = svr.getObjectById(disasterCaseObjectId, disatsterCaseObjectType, null);
			if (dboDisasterCase == null) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_no_disaster_case_found),
						I18n.getText(VC.dala_error_no_disaster_case_found), new JsonObject());
			} else {
				if (isUserPdnaAdmin) {
					if (dboDisasterCase.getStatus() != null && dboDisasterCase.getStatus().equals(VC.FINAL)) {
						jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_status_is_final),
								I18n.getText(VC.dala_error_status_is_final), new JsonObject());
					} else {
						assetClaims = svr.getObjectsByParentId(disasterCaseObjectId,
								SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
						if (assetClaims != null && !assetClaims.isEmpty()) {
							for (DbDataObject assetClaim : assetClaims.getItems()) {
								invalidateAssetClaim(sessionId, assetClaim.getObjectId(), httpRequest);
							}
						}
						disasterClaims.addDataItem(dboDisasterCase);
						svw.deleteObjects(disasterClaims, true, true);
						svw.dbCommit();
						jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_invalidate_disaster_case),
								I18n.getText(VC.dala_success_invalidate_disaster_case), new JsonObject());
					}
				} else {
					jrh.create(MessageType.ERROR,
							I18n.getText(VC.dala_error_user_must_belong_to_pdna_administrators_userGroup),
							I18n.getText(VC.dala_error_user_must_belong_to_pdna_administrators_userGroup),
							new JsonObject());
				}
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_invalidate_disaster_case);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that creates new LOCATION object
	 * 
	 * @param sessionId
	 * @param object_id
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/registerLocation/{sessionId}/{object_id}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response registerLocation(@PathParam("sessionId") String sessionId, @PathParam("object_id") Long object_id,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		DbWriter dbw = null;
		if (object_id == 0) {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_add_new_location),
					I18n.getText(VC.dala_success_add_new_location), new JsonObject());
		} else {
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_edit), I18n.getText(VC.dala_success_edit),
					new JsonObject());
		}

		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			dbw = new DbWriter();
			Location locationNew = null;

			if (formVals != null)
				locationNew = new Location(formVals);

			List<String> errors = locationNew.saveNewLocation(object_id, dbr, dbw, svr, svw);
			if (!errors.isEmpty()) {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_add_new_location), errors.toString(),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_add_new_location);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that set a status of a disaster claim to FINAL
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/changeDisasterClaimStatus/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response changeDisasterClaimStatus(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_change_disaster_claim_status),
				I18n.getText(VC.dala_success_change_disaster_claim_status), new JsonObject());
		String all = VC.EMPTY_STRING;
		DbDataArray disasterClaimsToSave = new DbDataArray();
		DbDataObject dbo = null;
		Long objId = 0L;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			all = formVals.get("objectId").get(0);
			String[] all_ids = all.split(VC.COMMA);
			for (String obj_id : all_ids) {
				objId = Long.parseLong(obj_id);
				dbo = svr.getObjectById(objId, SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
				dbo.setStatus(VC.FINAL);
				disasterClaimsToSave.addDataItem(dbo);
			}
			if (!disasterClaimsToSave.isEmpty()) {
				svw.saveObject(disasterClaimsToSave);
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_change_disaster_claim_status);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Deprecated
	@Path("/findAssetItemClaimsIdsFromDisasterClaim/{sessionId}/{objectId}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response findAssetItemClaimsIdsFromDisasterClaim(@PathParam("sessionId") String sessionId,
			@PathParam("objectId") long objectId) {
		String result = VC.EMPTY_STRING;
		SvReader svr = null;
		try {
			svr = new SvReader(sessionId);
			DbDataArray assetClaims = null;
			List<Long> itemsIds = new ArrayList<>();
			assetClaims = svr.getObjectsByParentId(objectId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			if (!assetClaims.isEmpty()) {
				for (DbDataObject dbo : assetClaims.getItems()) {
					DbDataArray items = svr.getObjectsByParentId(dbo.getObjectId(),
							SvReader.getTypeIdByName("ASSET_ITEM_CLAIM"), null);
					if (!items.isEmpty()) {
						for (DbDataObject item : items.getItems()) {
							itemsIds.add(item.getObjectId());
						}
					}
				}
			}

			if (!itemsIds.isEmpty()) {
				result = itemsIds.toString();
			}
		} catch (SvException e) {
			log4j.error("Error: " + ((SvException) e).getFormattedMessage(), e);
		} catch (Exception e) {
			log4j.error("General error: ", e);
		} finally {
			if (svr != null)
				svr.release();
		}
		return Response.status(200).entity(result).build();
	}

	/**
	 * WS that does case valuations for a given disaster claim
	 * 
	 * @param sessionId
	 * @param disasterClaimObjId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/valuate/{sessionId}/{disasterClaimObjId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response valuate(@PathParam("sessionId") String sessionId,
			@PathParam("disasterClaimObjId") long disasterClaimObjId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate), I18n.getText(VC.dala_success_valuate),
				new JsonObject());
		DbDataArray assetClaims = new DbDataArray();
		DbDataArray calculations = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			assetClaims = svr.getObjectsByParentId(disasterClaimObjId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			if (!assetClaims.isEmpty()) {
				// Calculate on level Asset
				for (DbDataObject assetclaim : assetClaims.getItems()) {
					calculations = svr.getObjectsByParentId(assetclaim.getObjectId(),
							SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
					DbDataObject calculation = null;
					if (calculations.size() == 1) {
						calculation = calculations.get(0);
					}
					boolean isNewCalculation = false;
					if (calculation == null) {
						calculation = new DbDataObject();
						calculation = ClaimCalculation.setDefaultValuesInTypeAsset(assetclaim);
						isNewCalculation = true;
					}
					new ClaimCalculation().assetClaimDataCalculate(assetclaim, calculation, isNewCalculation, dbr, svr,
							svw);
				}
				DbDataArray dba = svr.getObjectsByParentId(disasterClaimObjId,
						SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
				DbDataObject total = null;
				boolean isNewCalculation = false;
				if (dba.size() == 1) {
					total = dba.get(0);
				} else {
					total = new DbDataObject();
					total = ClaimCalculation.setDefaultValuesInTypeDisaster(disasterClaimObjId);
					isNewCalculation = true;
				}
				List<Long> assetsCalculationsIds = dbr.findChildCalculationsIdsForGivenParentId(disasterClaimObjId,
						VC.ASSET_CLAIM, svr);
				new ClaimCalculation().calculateTotal(total, assetsCalculationsIds, isNewCalculation, svr, svw);

				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate),
						I18n.getText(VC.dala_success_valuate), new JsonObject());
			} else {
				jrh.create(MessageType.WARNING, I18n.getText(VC.dala_no_asset_claim_found),
						I18n.getText(VC.dala_no_asset_claim_found), new JsonObject());
			}

		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_valuate);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that fetches the CLAIM CALCULATION records for all Asset claims for a
	 * given Disaster claim and returns the damage and loss per record
	 * 
	 * @param sessionId
	 * @param disasterClaimObjId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/getCalculations/{sessionId}/{disasterClaimObjId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getCalculations(@PathParam("sessionId") String sessionId,
			@PathParam("disasterClaimObjId") long disasterClaimObjId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbWriter dbw = null;
		DbReader dbr = null;
		DbDataArray assetClaims = new DbDataArray();
		DbDataArray calculations = new DbDataArray();
		DbDataObject calculation = new DbDataObject();
		DbDataObject assetType = new DbDataObject();
		JsonArray jArry = new JsonArray();
		JsonObject jObj = new JsonObject();
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId);) {
			dbw = new DbWriter();
			dbr = new DbReader();
			locale = getLocaleId(svr);
			assetClaims = svr.getObjectsByParentId(disasterClaimObjId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			if (!assetClaims.isEmpty()) {
				for (DbDataObject assetClaim : assetClaims.getItems()) {
					calculations = svr.getObjectsByParentId(assetClaim.getObjectId(),
							SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
					if (calculations.size() == 1) {
						calculation = calculations.get(0);
						assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
								SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
						jObj = dbw.generateAssetClaimJsonObject(calculation, assetClaim, locale, assetType, dbr, svr);
						jArry.add(jObj.getAsJsonObject());
					}
				}
				calculations = svr.getObjectsByParentId(disasterClaimObjId,
						SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
				if (calculations.size() == 1) {
					calculation = calculations.get(0);
					jObj = dbw.generateAssetClaimJsonObject(calculation, null, null, null, dbr, svr);
					jArry.add(jObj.getAsJsonObject());
				}
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_calculations),
					I18n.getText(VC.dala_success_get_calculations), jArry);

		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_calculations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that displays the formulas for damage and loss for given DISASTER CLAIM
	 * 
	 * @param sessionId
	 * @param disasterClaimObjId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getFormulasForDisasterClaim/{sessionId}/{disasterClaimObjId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getFormulasForDisasterClaim(@PathParam("sessionId") String sessionId,
			@PathParam("disasterClaimObjId") Long disasterClaimObjId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbDataArray assetClaims = null;
		JsonArray jArray = null;
		HelperMethods help = null;
		try (SvReader svr = new SvReader(sessionId);) {
			help = new HelperMethods();
			assetClaims = svr.getObjectsByParentId(disasterClaimObjId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			jArray = help.getFormulasForItems(assetClaims, svr);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_formulas),
					I18n.getText(VC.dala_success_get_formulas), jArray);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_formulas);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Calculate all damage,loss and total cost for each ASSET_CLAIM and store the
	 * results by disasters grouped by subsectors
	 * 
	 * @param sessionId
	 * @param httpRequest
	 * @return
	 */
	@Path("/calculateDLCummulative/{sessionId}/{disasterClaimObjId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response calculateDLCummulative(@PathParam("sessionId") String sessionId,
			@PathParam("disasterClaimObjId") Long disasterClaimObjId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbDataObject calcToSave = null;
		DLCumulative dlCumulative = null;
		DbReader dbr = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			dlCumulative = new DLCumulative();
			calcToSave = dlCumulative.calculateDamageAndLossPerSubsector(disasterClaimObjId, dbr, svr);
			if (calcToSave != null) {
				svw.saveObject(calcToSave);
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate),
					I18n.getText(VC.dala_success_valuate), new JsonObject());
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_calc_cumulative);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Get cumulative data by disaster
	 * 
	 * @param sessionId
	 * @param disasterClaimObjId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getDLCalculations/{sessionId}/{disasterClaimObjId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getDLCalculations(@PathParam("sessionId") String sessionId,
			@PathParam("disasterClaimObjId") Long disasterClaimObjId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = null;
		HelperMethods help = null;
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId);) {
			jArray = new JsonArray();
			help = new HelperMethods();
			locale = getLocaleId(svr);
			jArray = help.getDLCummulativeCalculations(disasterClaimObjId, locale, svr);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_calculations),
					I18n.getText(VC.dala_success_get_calculations), jArray);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_calculations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/getDALCalculationsPerRegion/{sessionId}/{disaster_id}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getDALCalculationsPerRegion(@PathParam("sessionId") String sessionId,
			@PathParam("disaster_id") long disaster_id, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		DbWriter dbw = null;
		JsonArray jArry = new JsonArray();
		JsonObject jObj = new JsonObject();
		DbDataObject disaster = new DbDataObject();
		List<String> regions = new ArrayList<>();
		String region = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId);) {
			dbw = new DbWriter();
			dbr = new DbReader();
			disaster = svr.getObjectById(disaster_id, SvReader.getTypeIdByName(VC.DISASTER), null);
			if (!Objects.isNull(disaster)) {
				regions = dbr.findDisasterRegions(disaster, svr);
				for (int i = 0; i < regions.size(); i++) {
					region = regions.get(i);
					// find all by disaster and region
					jObj = dbw.generateDALJObjectByRegion(region, disaster, dbr, svr);
					if (!Objects.isNull(jObj.getAsJsonObject().get("region-heading"))) {
						jArry.add(jObj.getAsJsonObject());
					}
				}
			}

			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_calculations),
					I18n.getText(VC.dala_success_get_calculations), jArry);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_calculations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that returns DAL calcualtions by ASSET TYPE CATEGORY
	 * 
	 * @param sessionId
	 * @param disaster_id - object_id of the disaster
	 * @param httpRequest
	 * @return
	 */
	@Path("/getDALCalculationsPerCategory/{sessionId}/{disaster_id}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getDALCalculationsPerCategory(@PathParam("sessionId") String sessionId,
			@PathParam("disaster_id") long disaster_id, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		try (SvReader svr = new SvReader(sessionId);) {
			DbDataObject disaster = svr.getObjectById(disaster_id, SvReader.getTypeIdByName(VC.DISASTER), null);
			if (disaster != null) {
				JsonArray jArry = new JsonArray();
				DbDataObject assetType = new DbDataObject();
				DbDataObject assetClaim = new DbDataObject();
				JsonObject result = new JsonObject();
				String category = VC.EMPTY_STRING;
				BigDecimal damage = new BigDecimal(0);
				BigDecimal loss = new BigDecimal(0);
				List<BigDecimal> costs = new ArrayList<>();
				DbDataArray assetClaims = new DbDataArray();
				DbDataArray claimCalculations = new DbDataArray();
				DbDataArray valuations = new DbDataArray();
				DbDataArray disasterClaims = svr.getObjectsByParentId(disaster_id,
						SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
				for (DbDataObject disasterClaim : disasterClaims.getItems()) {
					assetClaims = svr.getObjectsByParentId(disasterClaim.getObjectId(),
							SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
					for (DbDataObject ac : assetClaims.getItems()) {
						claimCalculations = svr.getObjectsByParentId(ac.getObjectId(),
								SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
						if (claimCalculations != null && !claimCalculations.isEmpty()) {
							valuations.addDataItem(claimCalculations.get(0));
						}
					}
				}
				TreeMap<String, List<BigDecimal>> assetTypeCosts = new TreeMap<String, List<BigDecimal>>();
				// Fill Map with values
				for (DbDataObject valuation : valuations.getItems()) {
					damage = new BigDecimal(valuation.getVal(VC.DAMAGE).toString());
					loss = new BigDecimal(valuation.getVal(VC.LOSS).toString());
					assetClaim = svr.getObjectById(valuation.getParentId(), SvReader.getTypeIdByName(VC.ASSET_CLAIM),
							null);
					assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
							SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
					category = assetType.getVal(VC.CATEGORY).toString();
					if (assetTypeCosts.containsKey(category)) {
						costs = assetTypeCosts.get(category);
						damage = costs.get(0).add(damage);
						loss = costs.get(1).add(loss);
						costs = new ArrayList<>();
					}
					costs.add(damage);
					costs.add(loss);
					assetTypeCosts.remove(category);
					assetTypeCosts.put(category, costs);
					costs = new ArrayList<>();
				}

				for (Entry<String, List<BigDecimal>> entry : assetTypeCosts.entrySet()) {
					JsonObject evaluations = new JsonObject();
					switch (entry.getKey()) {
					case VC.codeValue_11:
						category = "annual";
						break;
					case VC.codeValue_12:
						category = "perennial";
						break;
					case VC.codeValue_13:
						category = "crops_items";
						break;
					case VC.codeValue_21:
						category = "livestock";
						break;
					case VC.codeValue_22:
						category = "livestock_items";
						break;
					case VC.codeValue_31:
						category = "aquaculture";
						break;
					case VC.codeValue_32:
						category = "aquaculture_items";
						break;
					case VC.codeValue_41:
						category = "fishery";
						break;
					case VC.codeValue_42:
						category = "fishery_items";
						break;
					case VC.codeValue_51:
						category = "forestry";
						break;
					case VC.codeValue_52:
						category = "forestry_items";
						break;
					case VC.codeValue_61:
						category = "items_equipment";
						break;
					case VC.codeValue_62:
						category = "items_tools";
						break;
					case VC.codeValue_63:
						category = "items_infrastructure";
						break;
					case VC.codeValue_64:
						category = "items_land";
						break;
					}
					costs = entry.getValue();
					damage = costs.get(0);
					loss = costs.get(1);
					evaluations.addProperty("damage", damage);
					evaluations.addProperty("loss", loss);
					BigDecimal total = damage.add(loss);
					evaluations.addProperty("total", total);
					result.add(category, evaluations);
				}
				jArry.add(result);
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_calculations),
						I18n.getText(VC.dala_success_get_calculations), jArry);
			} else {
				throw (new SvException(VC.dala_error_no_disaster_found, svr.getInstanceUser()));
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_calculations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that returns cummulative statistics for cases with both damages and
	 * losses, only damages,only losses and average per damage and loss per case.
	 * 
	 * @param sessionId
	 * @param disaster_id = The object id of the disaster
	 * @param httpRequest
	 * @return
	 */
	@Path("/getDALCalculationsPerCase/{sessionId}/{disaster_id}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getDALCalculationsPerCase(@PathParam("sessionId") String sessionId,
			@PathParam("disaster_id") long disaster_id, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		try (SvReader svr = new SvReader(sessionId);) {
			JsonArray jArry = new JsonArray();
			DbDataObject disaster = svr.getObjectById(disaster_id, SvReader.getTypeIdByName(VC.DISASTER), null);
			if (disaster != null) {
				JsonObject resultObj = new JsonObject();
				JsonObject total = new JsonObject();
				JsonObject totalOnlyDamage = new JsonObject();
				JsonObject totalOnlyLoss = new JsonObject();
				int countTotal = 0;
				int countOnlyDamage = 0;
				int countOnlyLoss = 0;
				BigDecimal totalDamageLoss = new BigDecimal(0);
				BigDecimal totalDamage = new BigDecimal(0);
				BigDecimal totalLoss = new BigDecimal(0);
				BigDecimal result = new BigDecimal(0);
				DbDataArray assetClaims = new DbDataArray();
				DbDataObject claimCalculation = new DbDataObject();
				String damage = VC.EMPTY_STRING;
				String loss = VC.EMPTY_STRING;
				DbDataArray claimCalculations = new DbDataArray();
				DbDataArray disasterClaims = svr.getObjectsByParentId(disaster_id,
						SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
				for (DbDataObject disasterClaim : disasterClaims.getItems()) {
					assetClaims = svr.getObjectsByParentId(disasterClaim.getObjectId(),
							SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
					for (DbDataObject assetClaim : assetClaims.getItems()) {
						claimCalculations = svr.getObjectsByParentId(assetClaim.getObjectId(),
								SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
						if (claimCalculations != null && !claimCalculations.isEmpty()) {
							claimCalculation = claimCalculations.get(0);
							damage = claimCalculation.getVal(VC.DAMAGE).toString();
							loss = claimCalculation.getVal(VC.LOSS).toString();
							if (!damage.equals("0.00") && !loss.equals("0.00")) {
								totalDamageLoss = totalDamageLoss.add(new BigDecimal(damage));
								totalDamageLoss = totalDamageLoss.add(new BigDecimal(loss));
								++countTotal;
							} else if (!damage.equals("0.00") && loss.equals("0.00")) {
								totalDamage = totalDamage.add(new BigDecimal(damage));
								++countOnlyDamage;
							} else if (damage.equals("0.00") && !loss.equals("0.00")) {
								totalLoss = totalLoss.add(new BigDecimal(loss));
								++countOnlyLoss;
							}
						}
					}
				}
				if (countTotal == 0) {
					total.addProperty("total_cases_damage_and_loss_cnt", 0);
					total.addProperty("total_amount", 0);
					total.addProperty("total_amont_per_case", 0);
				} else {
					total.addProperty("total_cases_damage_and_loss_cnt", countTotal);
					total.addProperty("total_amount", totalDamageLoss);
					try {
						result = totalDamageLoss.divide(new BigDecimal(countTotal));
					} catch (Exception e) {
						result = totalDamageLoss.divide(new BigDecimal(countTotal), 2, RoundingMode.HALF_UP);
					}
					total.addProperty("total_amount_per_case", result);
				}

				if (countOnlyDamage == 0) {
					totalOnlyDamage.addProperty("total_cases_damage_cnt", 0);
					totalOnlyDamage.addProperty("total_damage", 0);
					totalOnlyDamage.addProperty("total_damage_per_case", 0);
				} else {
					totalOnlyDamage.addProperty("total_cases_damage_cnt", countOnlyDamage);
					totalOnlyDamage.addProperty("total_damage", totalDamage);
					try {
						result = totalDamage.divide(new BigDecimal(countOnlyDamage));
					} catch (Exception ex) {
						result = totalDamage.divide(new BigDecimal(countOnlyDamage), 2, RoundingMode.HALF_UP);
					}
					totalOnlyDamage.addProperty("total_damage_per_case", result);
				}

				if (countOnlyLoss == 0) {
					totalOnlyLoss.addProperty("total_cases_loss_cnt", 0);
					totalOnlyLoss.addProperty("total_loss", 0);
					totalOnlyLoss.addProperty("total_loss_per_case", 0);
				} else {
					totalOnlyLoss.addProperty("total_cases_loss_cnt", countOnlyLoss);
					totalOnlyLoss.addProperty("total_loss", totalLoss);
					try {
						result = totalLoss.divide(new BigDecimal(countOnlyLoss));
					} catch (Exception ex) {
						result = totalLoss.divide(new BigDecimal(countOnlyLoss), 2, RoundingMode.HALF_UP);
					}
					totalOnlyLoss.addProperty("total_loss_per_case", result);
				}
				resultObj.add("damage_and_loss", total);
				resultObj.add("damage", totalOnlyDamage);
				resultObj.add("loss", totalOnlyLoss);
				jArry.add(resultObj);
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_calculations),
						I18n.getText(VC.dala_success_get_calculations), jArry);
			} else {
				throw (new SvException(VC.dala_error_no_disaster_found, svr.getInstanceUser()));
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_calculations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that fetches the dependent locations filtered with the logged in user's
	 * attached SVAROG_ORG_UNITS
	 * 
	 * @param sessionId
	 * @param codeItemValue
	 * @return
	 */
	@Path("/getDependentDropdownOrgUnits/{sessionId}/{codeItemValue}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response getDependentDropdownOrgUnits(@PathParam("sessionId") String sessionId,
			@PathParam("codeItemValue") String codeItemValue) {
		ResponseHandler jrh = new ResponseHandler();
		String result = VC.EMPTY_STRING;
		String location_obj_id = VC.EMPTY_STRING;
		DbReader dbr = null;
		DbDataArray dependentLocations = new DbDataArray();
		JsonObject jobject = new JsonObject();
		List<String> unitNames = new ArrayList<>();
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			dependentLocations = dbr.getDependentArea(codeItemValue, svr);
			if (dependentLocations != null) {
				unitNames = dbr.getAllOrgUnitNamesPerUser(svr);
				if (!unitNames.contains(VC.HEADQUARTER)) {
					Boolean proceed = true;
					for (String unitName : unitNames) {
						if (codeItemValue.startsWith(unitName)) {
							proceed = false;
							break;
						}
					}
					if (proceed) {
						dependentLocations = dbr.filterDependentLocationsByOrgUnit(dependentLocations, unitNames);
					}
				}
			}
			location_obj_id = dbr.findLocationObjectId(codeItemValue, svr).toString();
			if (dependentLocations != null) {
				result = dependentLocations.toSimpleJson().toString();
				jobject = JsonParser.parseString(result).getAsJsonObject();
			}
			jobject.addProperty(VC.LOCATION_OBJ_ID, location_obj_id);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_dep_drop),
					I18n.getText(VC.dala_success_get_dep_drop), jobject);
		} catch (SvException e) {
			log4j.error("Error in dependent dropdown: " + ((SvException) e).getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_dep_drop_org_units);
		} catch (Exception e) {
			log4j.error("General error: ", e);
			return handleException(e, jrh, VC.dala_error_get_dep_drop_org_units);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/getDependentDropdown/{sessionId}/{tableName}/{codeItemValue}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response getDependentDropdown(@PathParam("sessionId") String sessionId,
			@PathParam("tableName") String tableName, @PathParam("codeItemValue") String codeItemValue) {
		ResponseHandler jrh = new ResponseHandler();
		String result = VC.EMPTY_STRING;
		String location_obj_id = VC.EMPTY_STRING;
		DbReader dbr = null;
		DbDataArray getDependentCodeListItem = null;
		JsonObject jobject = new JsonObject();
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			switch (tableName) {
			case VC.ENTITY:
			case VC.DISASTER_CLAIM:
			case VC.ASSET_CLAIM:
			case VC.AREA_LOCATION:
			case VC.LOCATION:
				getDependentCodeListItem = dbr.getDependentArea(codeItemValue, svr);
				location_obj_id = dbr.findLocationObjectId(codeItemValue, svr).toString();
				break;
			case VC.ASSET_TYPE:
				getDependentCodeListItem = dbr.getDependentAssetType(codeItemValue, svr);
				break;
			case VC.DISASTER:
				getDependentCodeListItem = dbr.getDependentDisasterType(codeItemValue, svr);
				break;
			default:
				break;
			}
			if (getDependentCodeListItem != null) {
				result = getDependentCodeListItem.toSimpleJson().toString();
				jobject = JsonParser.parseString(result).getAsJsonObject();
			}
			if (!location_obj_id.equals(VC.EMPTY_STRING)) {
				jobject.addProperty(VC.LOCATION_OBJ_ID, location_obj_id);
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_dep_drop),
					I18n.getText(VC.dala_success_get_dep_drop), jobject);
		} catch (SvException e) {
			log4j.error("Error in dependent dropdown: " + ((SvException) e).getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_dep_drop_org_units);
		} catch (Exception e) {
			log4j.error("General error: ", e);
			return handleException(e, jrh, VC.dala_error_get_dep_drop_org_units);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/getDependentDropdownCustom/{sessionId}/{tableName}/{codeItemValue}")
	@POST
	@Produces("text/html;charset=utf-8")
	public Response getDependentDropdownCustom(@PathParam("sessionId") String sessionId,
			@PathParam("tableName") String tableName, @PathParam("codeItemValue") String codeItemValue,
			MultivaluedMap<String, String> formVals) {
		ResponseHandler jrh = new ResponseHandler();
		String parentLocationId = VC.EMPTY_STRING;
		DbDataArray getDependentCodeListItem = null;
		DbReader dbr = null;
		DbWriter dbw = null;
		JsonArray jArry = null;
		JsonObject jObj = null;
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			dbw = new DbWriter();
			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						if (entry.getKey().equals("parentLocationId")) {
							if (!Objects.isNull(entry.getValue())) {
								parentLocationId = entry.getValue().get(0);
							}
						}
					}
				}
			}
			if (!parentLocationId.equals(VC.EMPTY_STRING)) {
				getDependentCodeListItem = dbr.findDependentLocations(codeItemValue, parentLocationId, svr);
			}
			jArry = new JsonArray();
			jObj = new JsonObject();
			for (DbDataObject location : getDependentCodeListItem.getItems()) {
				jObj = dbw.generateLocationCustomObject(location, dbr, svr);
				jArry.add(jObj.getAsJsonObject());
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_dep_drop),
					I18n.getText(VC.dala_success_get_dep_drop), jArry);
		} catch (SvException e) {
			log4j.error("Error in dependent dropdown: " + ((SvException) e).getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_dep_drop_org_units);
		} catch (Exception e) {
			log4j.error("General error: ", e);
			return handleException(e, jrh, VC.dala_error_get_dep_drop_org_units);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Deprecated
	@Path("/getCoordinates/{sessionId}/{disasterClaimObjId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getCoordinates(@PathParam("sessionId") String sessionId,
			@PathParam("disasterClaimObjId") long disasterClaimObjId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArry = new JsonArray();
		JsonObject objData = new JsonObject();
		JsonObject objMain = new JsonObject();
		try (SvReader svr = new SvReader(sessionId);) {
			DbDataArray dba = new DbDataArray();
			dba = svr.getObjectsByParentId(disasterClaimObjId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);

			if (!dba.isEmpty()) {
				for (DbDataObject assetclaim : dba.getItems()) {
					boolean getFromLocation = true;
					if (!Objects.isNull(assetclaim.getVal(VC.LATITUDE))
							&& !Objects.isNull(assetclaim.getVal(VC.LONGITUDE))) {
						if (!assetclaim.getVal(VC.LATITUDE).toString().equals("0.0000")
								&& !assetclaim.getVal(VC.LONGITUDE).toString().equals("0.0000")) {
							objData.addProperty(VC.LATITUDE, assetclaim.getVal(VC.LATITUDE).toString());
							objData.addProperty(VC.LONGITUDE, assetclaim.getVal(VC.LONGITUDE).toString());
							getFromLocation = false;
						}

					}
					if (getFromLocation) {
						if (!Objects.isNull(assetclaim.getVal(VC.LOCATION_OBJ_ID))) {
							DbDataObject location = svr.getObjectById(
									Long.parseLong(assetclaim.getVal(VC.LOCATION_OBJ_ID).toString()),
									SvReader.getTypeIdByName(VC.LOCATION), null);
							if (!Objects.isNull(location)) {
								if (!Objects.isNull(location.getVal(VC.LATITUDE))
										&& !Objects.isNull(location.getVal(VC.LONGITUDE))) {
									if (!location.getVal(VC.LATITUDE).toString().equals("0.0000")
											&& !location.getVal(VC.LONGITUDE).toString().equals("0.0000")) {
										objData.addProperty(VC.LATITUDE, location.getVal(VC.LATITUDE).toString());
										objData.addProperty(VC.LONGITUDE, location.getVal(VC.LONGITUDE).toString());
									}
								}
							}
						}
					}

					if (objData.has(VC.LATITUDE) && objData.has(VC.LONGITUDE)) {
						objMain.add(assetclaim.getObjectId().toString(), objData.getAsJsonObject());
						jArry.add(objMain);
						objData = new JsonObject();
						objMain = new JsonObject();
					}
				}
			}

			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_data),
					I18n.getText(VC.dala_success_get_data), jArry);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_data);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS for getting disaster details on map
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/getCoordinates/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getCoordinates(@PathParam("sessionId") String sessionId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArry = new JsonArray();
		try (SvReader svr = new SvReader(sessionId);) {
			String tableName = VC.EMPTY_STRING;
			Long objectId = 0L;
			Long locationObjId = 0L;
			if (formVals.containsKey(VC.TABLE_NAME)) {
				tableName = formVals.get(VC.TABLE_NAME).get(0).toString();
			}
			if (formVals.containsKey(VC.OBJECT_ID)) {
				objectId = Long.valueOf(formVals.get(VC.OBJECT_ID).get(0).toString());
			}
			if (formVals.containsKey(VC.LOCATION_OBJ_ID)) {
				locationObjId = Long.valueOf(formVals.get(VC.LOCATION_OBJ_ID).get(0).toString());
			}
			switch (tableName) {
			case VC.DISASTER_CLAIM:
				jArry = createJsonOfDisasterClaimCoordinates(objectId, svr);
				break;
			case VC.DISASTER:
				jArry = createJsonOfDisasterCoordinates(objectId, svr);
				break;
			case VC.LOCATION:
				jArry = createJsonOfLocationCoordinates(locationObjId, objectId, svr);
			default:
				break;
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_data),
					I18n.getText(VC.dala_success_get_data), jArry);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_data);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Method that get all higer level org units that have associated asset claims
	 * with coordinates
	 * 
	 * @param sessionId
	 * @param disasterObjId
	 * @param httpRequest
	 * @return
	 * @throws SvException
	 */
	@Path("/getChildCoordinates/{sessionId}/{disasterObjId}")
	@GET
	@Produces("application/json")
	public Response getChildCoordinates(@PathParam("sessionId") String sessionId,
			@PathParam("disasterObjId") Long disasterObjId, @Context HttpServletRequest httpRequest)
			throws SvException {
		ResponseHandler jrh = new ResponseHandler();
		DbDataObject disaster = new DbDataObject();
		Long locationObjId = 0L;
		DbReader dbr = null;
		DbDataArray childLocations = new DbDataArray();
		JsonArray jArray = new JsonArray();
		JsonObject jObj = null;
		JsonObject inner = null;
		DbDataObject disasterLocationObj = new DbDataObject();
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			disaster = svr.getObjectById(disasterObjId, SvReader.getTypeIdByName(VC.DISASTER), null);
			if (disaster != null) {
				if (disaster.getVal(VC.LOCATION) != null) {
					locationObjId = Long.parseLong(disaster.getVal(VC.LOCATION_OBJ_ID).toString());
					disasterLocationObj = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION), null);
					childLocations = dbr.getChildLocations(disasterLocationObj, svr);
					DbDataArray claims = svr.getObjectsByParentId(disasterObjId,
							SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
					for (DbDataObject childLocation : childLocations.getItems()) {
						if (dbr.checkIfLocationHasClaims(childLocation, claims, svr)) {
							jObj = new JsonObject();
							inner = new JsonObject();
							inner.addProperty(VC.LONGITUDE, childLocation.getVal(VC.LONGITUDE).toString());
							inner.addProperty(VC.LATITUDE, childLocation.getVal(VC.LATITUDE).toString());
							jObj.add(childLocation.getObjectId().toString(), inner);
							jArray.add(jObj);
						}
					}
				}
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_data),
					I18n.getText(VC.dala_success_get_data), jArray);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_data);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Method that creates json Response for cummulative damage and loss
	 * 
	 * @param disasterObjId
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	private JsonArray createJsonOfDisasterCoordinates(Long disasterObjId, SvReader svr) throws SvException {
		DbReader dbr = new DbReader();
		JsonArray jArry = new JsonArray();
		JsonObject objMain = new JsonObject();
		JsonObject jObj = new JsonObject();
		String disasterLocation = VC.EMPTY_STRING;
		List<String> coords = new ArrayList<>();
		BigDecimal sumDamage = new BigDecimal(0);
		BigDecimal sumLoss = new BigDecimal(0);
		int numCases = 0;
		DbDataObject disaster = svr.getObjectById(disasterObjId, SvReader.getTypeIdByName(VC.DISASTER), null);
		if (disaster != null) {
			if (disaster.getVal(VC.LOCATION) != null) {
				disasterLocation = disaster.getVal(VC.LOCATION).toString();
				if (disaster.getVal(VC.LOCATION_OBJ_ID) != null) {
					coords = dbr.getLocationCoordinates(disaster, svr);
					objMain.addProperty(VC.LOCATION, disasterLocation);
					if (coords.size() == 2) {
						objMain.addProperty(VC.LONGITUDE, coords.get(0).toString());
						objMain.addProperty(VC.LATITUDE, coords.get(1).toString());
					}
				}
			}
			DbDataArray claims = svr.getObjectsByParentId(disaster.getObjectId(),
					SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
			for (DbDataObject claim : claims.getItems()) {
				DbDataArray assetClaims = svr.getObjectsByParentId(claim.getObjectId(),
						SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
				BigDecimal damage = dbr.getDamageOrLossForClaim(claim, VC.DAMAGE, svr);
				BigDecimal loss = dbr.getDamageOrLossForClaim(claim, VC.LOSS, svr);
				sumDamage = sumDamage.add(damage);
				sumLoss = sumLoss.add(loss);
				numCases += assetClaims.size();
			}
		}
		objMain.addProperty(VC.TOTAL_CLAIMS, String.valueOf(numCases));
		objMain.addProperty("TOTAL_DAMAGE", String.valueOf(sumDamage));
		objMain.addProperty("TOTAL_LOSS", String.valueOf(sumLoss));
		jObj.add(disasterObjId.toString(), objMain);
		jArry.add(jObj);
		return jArry;
	}

	/**
	 * Method that gets cummulative damage and loss for given org unit
	 * 
	 * @param locationObjId
	 * @param disasterObjId
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonArray createJsonOfLocationCoordinates(Long locationObjId, Long disasterObjId, SvReader svr)
			throws SvException {
		BigDecimal sumDamage = new BigDecimal(0);
		BigDecimal sumLoss = new BigDecimal(0);
		int numCases = 0;
		String level = VC.EMPTY_STRING;
		String locationCode = VC.EMPTY_STRING;
		String assetLocationLevel = VC.EMPTY_STRING;
		String assetLocaionCode = VC.EMPTY_STRING;
		String parentCodeValue = VC.EMPTY_STRING;
		DbReader dbr = new DbReader();
		JsonArray jArry = new JsonArray();
		JsonObject objMain = new JsonObject();
		JsonObject jObj = new JsonObject();
		DbDataArray assetClaims = null;
		DbDataObject location = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION), null);
		if (location != null) {
			level = location.getVal(VC.LEVEL).toString();
			locationCode = location.getVal(VC.LEVEL + "_" + level).toString();
			assetLocationLevel = String.valueOf(Integer.parseInt(level) + 1);
		}
		switch (level) {
		case "1":
			parentCodeValue = VC.STATE;
			break;
		case "2":
			parentCodeValue = VC.REGION;
			break;
		case "3":
			parentCodeValue = VC.MUNICIPALITY;
			break;
		case "4":
			parentCodeValue = VC.COMMUNITY;
			break;
		}
		String locationName = dbr.findLabelNameByCode(locationCode, parentCodeValue, svr);
		DbDataObject disaster = svr.getObjectById(disasterObjId, SvReader.getTypeIdByName(VC.DISASTER), null);
		DbDataArray claims = svr.getObjectsByParentId(disaster.getObjectId(),
				SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
		for (DbDataObject claim : claims.getItems()) {
			DbSearchExpression srchExpr = new DbSearchExpression();
			DbSearchCriterion filter = new DbSearchCriterion(VC.PARENT_ID, DbCompareOperand.EQUAL, claim.getObjectId());
			srchExpr.addDbSearchItem(filter);
			assetClaims = svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null, 0, 0);
			for (DbDataObject assetClaim : assetClaims.getItems()) {
				DbDataObject assetLocation = svr.getObjectById(
						Long.parseLong(assetClaim.getVal(VC.LOCATION_OBJ_ID).toString()),
						SvReader.getTypeIdByName(VC.LOCATION), null);
				if (assetLocation.getVal(VC.LEVEL + "_" + assetLocationLevel) != null) {
					assetLocaionCode = assetLocation.getVal(VC.LEVEL + "_" + assetLocationLevel).toString();
				}
				if (assetLocaionCode.contains(locationCode)) {
					BigDecimal damage = dbr.getDamageOrLossForClaim(assetClaim, VC.DAMAGE, svr);
					BigDecimal loss = dbr.getDamageOrLossForClaim(assetClaim, VC.LOSS, svr);
					sumDamage = sumDamage.add(damage);
					sumLoss = sumLoss.add(loss);
					++numCases;
				}
			}
		}
		objMain.addProperty(VC.LOCATION, locationName);
		objMain.addProperty(VC.TOTAL_CLAIMS, String.valueOf(numCases));
		objMain.addProperty("TOTAL_DAMAGE", String.valueOf(sumDamage));
		objMain.addProperty("TOTAL_LOSS", String.valueOf(sumLoss));
		jObj.add(locationObjId.toString(), objMain);
		jArry.add(jObj);
		return jArry;

	}

	private JsonArray createJsonOfDisasterClaimCoordinates(Long DisasterClaimObjectId, SvReader svr)
			throws SvException {
		JsonArray jArry = new JsonArray();
		JsonObject objData = new JsonObject();
		JsonObject objMain = new JsonObject();
		DbDataArray dba = new DbDataArray();
		dba = svr.getObjectsByParentId(DisasterClaimObjectId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
		if (!dba.isEmpty()) {
			for (DbDataObject assetclaim : dba.getItems()) {
				boolean getFromLocation = true;
				if (!Objects.isNull(assetclaim.getVal(VC.LATITUDE))
						&& !Objects.isNull(assetclaim.getVal(VC.LONGITUDE))) {
					if (!assetclaim.getVal(VC.LATITUDE).toString().equals("0.0000")
							&& !assetclaim.getVal(VC.LONGITUDE).toString().equals("0.0000")) {
						objData.addProperty(VC.LATITUDE, assetclaim.getVal(VC.LATITUDE).toString());
						objData.addProperty(VC.LONGITUDE, assetclaim.getVal(VC.LONGITUDE).toString());
						getFromLocation = false;
					}
				}
				if (getFromLocation) {
					if (!Objects.isNull(assetclaim.getVal(VC.LOCATION_OBJ_ID))) {
						DbDataObject location = svr.getObjectById(
								Long.parseLong(assetclaim.getVal(VC.LOCATION_OBJ_ID).toString()),
								SvReader.getTypeIdByName(VC.LOCATION), null);
						if (!Objects.isNull(location)) {
							if (!Objects.isNull(location.getVal(VC.LATITUDE))
									&& !Objects.isNull(location.getVal(VC.LONGITUDE))) {
								if (!location.getVal(VC.LATITUDE).toString().equals("0.0000")
										&& !location.getVal(VC.LONGITUDE).toString().equals("0.0000")) {
									objData.addProperty(VC.LATITUDE, location.getVal(VC.LATITUDE).toString());
									objData.addProperty(VC.LONGITUDE, location.getVal(VC.LONGITUDE).toString());
								}
							}
						}
					}
				}
				if (objData.has(VC.LATITUDE) && objData.has(VC.LONGITUDE)) {
					objMain.add(assetclaim.getObjectId().toString(), objData.getAsJsonObject());
					jArry.add(objMain);
					objData = new JsonObject();
					objMain = new JsonObject();
				}
			}
		}
		return jArry;
	}

	@Path("/getTargetLabelValue/{sessionId}/{code_value}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response getTargetLabelValue(@PathParam("sessionId") String sessionId,
			@PathParam("code_value") String code_value) {
		String labelValue = VC.EMPTY_STRING;
		try {
			switch (code_value) {
			case VC.codeValue_1:
				labelValue = VC.single_entity;
				break;
			case VC.codeValue_2:
				labelValue = VC.single_state;
				break;
			case VC.codeValue_3:
				labelValue = VC.single_region;
				break;
			case VC.codeValue_4:
				labelValue = VC.single_municipality;
				break;
			case VC.codeValue_5:
				labelValue = VC.single_community;
				break;
			case VC.codeValue_6:
				labelValue = VC.single_village;
				break;
			default:
				break;
			}
		} catch (Exception e) {
			log4j.error("General error: ", e);
		}
		return Response.status(200).entity(labelValue).build();
	}

	@Path("/getDisastersObjIds/{sessionId}")
	@POST
	@Produces("text/html;charset=utf-8")
	public Response getDisastersObjIds(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		List<Long> ids = new ArrayList<>();
		DbDataArray dba = null;
		DbReader dbr = null;
		try (SvReader svr = new SvReader(sessionId)) {
			String disasterClass = VC.EMPTY_STRING;
			String disasterType = VC.EMPTY_STRING;
			Long disasterTypeId = SvCore.getTypeIdByName(VC.DISASTER);
			dbr = new DbReader();
			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						switch (entry.getKey()) {
						case VC.DISASTER_MAINCLASS:
							disasterClass = entry.getValue().get(0);
							break;
						case VC.SPECIFIC_DISASTER:
							disasterType = entry.getValue().get(0);
							break;
						default:
							break;
						}
					}
				}
				if (!disasterType.equals(VC.EMPTY_STRING)) {
					dba = dbr.searchForObjects(disasterTypeId, VC.TYPE_CODELIST, disasterType, svr);
				} else if (!disasterClass.equals(VC.EMPTY_STRING)) {
					dba = dbr.searchForObjects(disasterTypeId, VC.TYPE, disasterClass, svr);
				}
				if (!dba.isEmpty()) {
					for (DbDataObject dbo : dba.getItems()) {
						ids.add(dbo.getObjectId());
					}
				}
			}
		} catch (Exception e) {
			log4j.error("General error: ", e);
			return handleException(e, jrh, VC.error_getDisastersObjIds);
		}
		return Response.status(200).entity(ids.toString()).build();
	}

	/**
	 * WS that creates link between ENTITY/AREA_LOCATION and DISASTER CLAIM
	 */
	@Path("/linkObjectAndDisasterClaim/{session_id}/{objId}/{disasterClaimObjId}/{objectTableName}")
	@GET
	@Produces("application/json")
	public Response linkObjectAndDisasterClaim(@PathParam("session_id") String sessionId,
			@PathParam("objId") Long objId, @PathParam("disasterClaimObjId") Long disasterClaimObjId,
			@PathParam("objectTableName") String objectTableName, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr); SvLink svl = new SvLink(svr)) {
			if (DbWriter.linkObjectAndDisasterClaim(disasterClaimObjId, objectTableName, objId, svl, svr, svw)) {
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.link_success_created),
						I18n.getText(VC.link_success_created), new JsonObject());
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.link_error_created), I18n.getText(VC.link_error_created),
						new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.link_error_created);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/getExistingAdditionalCld/{sessionId}")
	@POST
	@Produces("application/json")
	public Response getExistingAdditionalCld(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArry = new JsonArray();
		JsonObject jObj = new JsonObject();
		DbReader dbr = null;
		DbWriter dbw = null;
		try (SvReader svr = new SvReader(sessionId)) {
			dbw = new DbWriter();
			dbr = new DbReader();
			DbDataObject assetClaim = null;
			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						if (entry.getKey().equals(VC.ASSET_CLAIM_ID)) {
							assetClaim = svr.getObjectById(Long.parseLong(entry.getValue().get(0)),
									SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
						}
					}
				}
			}

			if (!Objects.isNull(assetClaim)) {
				DbDataObject assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
						SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
				if (!Objects.isNull(assetType)) {
					DbDataArray clds = dbr.getObjectsByDenotmField(VC.CLD_BASIC, VC.ASSET_TYPE_ID,
							assetType.getObjectId(), svr);
					String secondTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(), svr);
					DbDataObject additional = null;
					for (DbDataObject cld : clds.getItems()) {
						if (!secondTableName.equals(VC.EMPTY_STRING)) {
							DbDataArray additional_tables = svr.getObjectsByParentId(cld.getObjectId(),
									SvReader.getTypeIdByName(secondTableName), null);
							if (!additional_tables.isEmpty()) {
								additional = additional_tables.get(0);
							}
						}
						jObj = dbw.getCldData(cld, secondTableName, additional, dbr, svr);
						jArry.add(jObj.getAsJsonObject());
					}
				}
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_asset_types),
					I18n.getText(VC.dala_success_get_asset_types), jArry);
		} catch (Exception e) {
			log4j.error("General error: ", e);
			return handleException(e, jrh, VC.dala_error_get_asset_types);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that get the values for the appropriate ASSET TYPE
	 * 
	 * @param sessionId
	 * @param assetClaimId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getAppropriateAssetTypeValues/{sessionId}/{assetClaimId}")
	@GET
	@Produces("application/json")
	public Response getAppropriateAssetTypeValues(@PathParam("sessionId") String sessionId,
			@PathParam("assetClaimId") Long assetClaimId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArry = new JsonArray();
		JsonObject jObj = new JsonObject();
		DbDataObject assetClaim = null;
		DbDataObject assetType = null;
		HelperMethods help = null;
		try (SvReader svr = new SvReader(sessionId)) {
			help = new HelperMethods();
			assetClaim = svr.getObjectById(assetClaimId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			if (assetClaim != null) {
				assetType = svr.getObjectById(Long.parseLong(assetClaim.getVal(VC.ASSET_TYPE_ID).toString()),
						SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			}
			jObj.addProperty("ASSET_TYPE.OBJECT_ID", assetType.getObjectId());
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.SUBSECTOR, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.CATEGORY, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.TYPE, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.ADDITIONAL, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.NAME, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.ASSET_NAME, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.UNIT, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.CURRENCY, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.REPLACEMENT_COST_UNIT, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.STD_INCOME_PER_UNIT, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.EXPECTED_YIELD, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.STANDARD_RECOVERY, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.ESTIMATED_PRICE, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.EXPECTED_YIELD, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.CATCH_PER_DAY, jObj, svr);
			help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_TYPE, VC.NOTE, jObj, svr);
			jArry.add(jObj);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_asset_types),
					I18n.getText(VC.dala_success_get_asset_types), jArry);
		} catch (Exception e) {
			log4j.error("General error ин getAppropriateAssetTypeValues: ", e);
			return handleException(e, jrh, VC.dala_error_get_asset_types);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@GET
	@Path("/generatePdf/{session_id}/{disasterClaimObjectId}/{reportname}")
	@Produces("application/pdf")
	public StreamingOutput generatePdf(@PathParam("session_id") final String sessionId,
			@PathParam("disasterClaimObjectId") final long disasterClaimObjectId,
			@PathParam("reportname") final String reportname, @Context HttpServletRequest httpRequest) {
		return new StreamingOutput() {
			public void write(OutputStream output) {
				SvReader svr = null;
				try {
					svr = new SvReader(sessionId);
					// get
					String printParam = SvConf.getParam(VC.printJrxmlPath);
					Properties rb = new Properties();
					rb.put(VC.printJrxmlPath, printParam);
					switch (reportname) {
					case VC.claim_calculation:
						rb.put(VC.claimId, disasterClaimObjectId);
						break;
					case VC.dl_indicators:
					case VC.dependent_items:
						rb.put(VC.OBJECT_ID, disasterClaimObjectId);
						rb.put(VC.locale_code, SvConf.getDefaultLocale());
						break;
					default:
						rb.put(VC.OBJECT_ID, disasterClaimObjectId);
						break;
					}
					ByteArrayOutputStream bstr = new ByteArrayOutputStream();
					byte[] data = bstr.toByteArray();
					IOUtils.write(data, output);
					GeneratePdf.executeReport(rb, reportname, VC.PDF, output, svr.dbGetConn(), svr);
				} catch (Exception e) {
					log4j.error("Error printing PDF!", e);
				} finally {
					if (svr != null)
						svr.release();
				}
			}
		};
	}

	/**
	 * WS that generates PDF or XLS preview for indicators report
	 * 
	 * @param sessionId
	 * @param calcNumber
	 * @param reportname
	 * @param outputType
	 * @param httpRequest
	 * @return
	 */
	@GET
	@Path("/generateIndicatorsReport/{session_id}/{calcNumber}/{reportname}/{outputType}")
	@Produces("application/vnd.ms-excel")
	public Response generateIndicatorsReport(@PathParam("session_id") final String sessionId,
			@PathParam("calcNumber") final long calcNumber, @PathParam("reportname") final String reportname,
			@PathParam("outputType") final String outputType, @Context HttpServletRequest httpRequest) {
		StreamingOutput fileStream = null;
		fileStream = new StreamingOutput() {
			public void write(OutputStream output) {
				SvReader svr = null;
				try {
					svr = new SvReader(sessionId);
					// get
					String printParam = SvConf.getParam(VC.printJrxmlPath);
					Properties rb = new Properties();
					rb.put(VC.printJrxmlPath, printParam);
					rb.put(VC.OBJECT_ID, calcNumber);
					rb.put(VC.locale_code, SvConf.getDefaultLocale());
					ByteArrayOutputStream bstr = new ByteArrayOutputStream();
					byte[] data = bstr.toByteArray();
					IOUtils.write(data, output);
					GeneratePdf.executeReport(rb, reportname, outputType, output, svr.dbGetConn(), svr);
				} catch (Exception e) {
					log4j.error("Error printing PDF!", e);
				} finally {
					if (svr != null)
						svr.release();
				}
			}
		};
		return Response.ok(fileStream, MediaType.APPLICATION_OCTET_STREAM).header("content-disposition",
				"attachment; filename = " + reportname + VC.DOT + outputType.toLowerCase()).build();
	}

	/**
	 * WS for generating reports with multiple params
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@POST
	@Path("/generateReportWithMultipleCriteria/{session_id}")
	@Produces("application/vnd.ms-excel")
	public Response generateReportWithMultipleCriteria(@PathParam("session_id") final String sessionId,
			final MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		StreamingOutput fileStream = null;
		String reportName = VC.EMPTY_STRING;
		String outputType = VC.EMPTY_STRING;
		if (formVals.get(VC.REPORT_NAME) != null) {
			reportName = formVals.get(VC.REPORT_NAME).get(0).toString();
		}
		if (formVals.get(VC.OUTPUT_TYPE) != null) {
			outputType = formVals.get(VC.OUTPUT_TYPE).get(0).toString();
		}
		fileStream = new StreamingOutput() {
			public void write(OutputStream output) {
				SvReader svr = null;
				String reportName = VC.EMPTY_STRING;
				String outputType = VC.EMPTY_STRING;
				try {
					svr = new SvReader(sessionId);
					HelperMethods help = new HelperMethods();
					String printParam = SvConf.getParam(VC.printJrxmlPath);
					Properties rb = new Properties();
					rb.put(VC.printJrxmlPath, printParam);
					if (formVals.get(VC.REPORT_NAME) != null) {
						reportName = formVals.get(VC.REPORT_NAME).get(0).toString();
					}
					if (formVals.get(VC.OUTPUT_TYPE) != null) {
						outputType = formVals.get(VC.OUTPUT_TYPE).get(0).toString();
					}
					rb.put(VC.output_type, outputType);
					help.fillProperiesPerReportName(rb, reportName, formVals);
					ByteArrayOutputStream bstr = new ByteArrayOutputStream();
					byte[] data = bstr.toByteArray();
					IOUtils.write(data, output);
					GeneratePdf.executeReport(rb, reportName, outputType, output, svr.dbGetConn(), svr);
				} catch (Exception e) {
					log4j.error("Error printing PDF!", e);
				} finally {
					if (svr != null)
						svr.release();
				}
			}
		};
		return Response.ok(fileStream, MediaType.APPLICATION_OCTET_STREAM).header("content-disposition",
				"attachment; filename = " + reportName + VC.DOT + outputType.toLowerCase()).build();
	}

	/**
	 * Custom getTableUISchema
	 */
	@Path("/getTableUISchema/{sessionId}/{table_name}/{type}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTableUISchema(@PathParam("sessionId") String sessionId,
			@PathParam("table_name") String table_name, @PathParam("type") String assetTypeCategory,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		// String result = VC.EMPTY_STRING;
		Gson gson = new Gson();
		JsonObject jsonData = new JsonObject();
		DbReader dbr = new DbReader();
		try (SvReader svr = new SvReader(sessionId);) {
			String secondTableName = VC.EMPTY_STRING;
			String assetTypeType = VC.EMPTY_STRING;
			boolean isExistingObject = false;
			DbDataObject assetClaim;
			DbDataObject assetType;
			if (table_name.equals(VC.CLD_BASIC)) {
				if (assetTypeCategory.contains("_")) {
					String[] parts = assetTypeCategory.split("_");
					if (parts.length == 2) {
						if (parts[1].contains("existing")) {
							isExistingObject = true;
							assetTypeCategory = parts[0];
						}
					}
				}
				if (assetTypeCategory.matches("\\d*")) {
					assetClaim = svr.getObjectById(Long.parseLong(assetTypeCategory),
							SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
					if (!Objects.isNull(assetClaim)) {
						assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
								SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
						if (!Objects.isNull(assetType)) {
							assetTypeCategory = assetType.getVal(VC.CATEGORY).toString();
							if (assetTypeCategory.equals(VC.codeValue_31)) {
								assetTypeType = assetType.getVal(VC.TYPE).toString();
							}
							if (assetTypeCategory.equals(VC.codeValue_41)) {
								assetTypeType = assetType.getVal(VC.TYPE).toString();
							}
							secondTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(),
									svr);
						}
					}
				}

			} else if (table_name.equals(VC.DISASTER_CLAIM)) {
				if (assetTypeCategory.contains("-")) {
					String[] parts = assetTypeCategory.split("-");
					if (parts.length == 2) {
						if (parts[0].equals("disaster")) {
							assetTypeCategory = parts[1];
						}
					}
				}
			}
			DbDataArray fields = dbr.findFieldList(table_name, assetTypeCategory, assetTypeType, svr);

			switch (table_name) {
			case VC.DISASTER_CLAIM:
				switch (assetTypeCategory) {
				case VC.legal:
				case VC.physical:
					DbDataArray fieldsFromSecondTable = dbr.findFieldList(VC.ENTITY, assetTypeCategory, assetTypeType,
							svr);
					for (DbDataObject dbo : fieldsFromSecondTable.getItems()) {
						fields.addDataItem(dbo);
					}
				default:
					break;
				}
				break;
			case VC.CLD_BASIC:
				if (!secondTableName.equals(VC.EMPTY_STRING)) {
					DbDataArray fieldsFromSecondTable = dbr.findFieldList(secondTableName, assetTypeCategory,
							assetTypeType, svr);
					for (DbDataObject dbo : fieldsFromSecondTable.getItems()) {
						fields.addDataItem(dbo);
					}
				}
				break;
			default:
				break;
			}

			for (DbDataObject field : fields.getItems()) {
				JsonObject jsonreactGUI = null;
				JsonObject jsonObj = null;
				JsonObject jsonUISchema = null;
				String fieldName = field.getVal(VC.FIELD_NAME).toString();

				if (!fieldName.equalsIgnoreCase(VC.PKID)) {
					if (field.getVal(VC.GUI_METADATA) != null) {
						jsonObj = gson.fromJson(field.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
					}
					if (jsonObj != null && jsonObj.has(VC.REACT)) {
						jsonreactGUI = (JsonObject) jsonObj.get(VC.REACT);
					}
					if (jsonreactGUI != null && jsonreactGUI.has(VC.UISCHEMA)) {
						jsonUISchema = (JsonObject) jsonreactGUI.get(VC.UISCHEMA);
					}

					if (isExistingObject) {
						// \"ui:readonly\":true
						JsonObject readonlyValue = new JsonObject();
						readonlyValue.add("ui:readonly", new JsonParser().parse("true"));
						jsonData.add(fieldName, readonlyValue);
					}

					if (jsonUISchema != null) {
						String groupPath = null;
						if (jsonreactGUI != null && jsonreactGUI.has(VC.GROUPPATH)) { // gouppath
																						// found
							groupPath = jsonreactGUI.get(VC.GROUPPATH).getAsString();
							if (groupPath.equals("location.info") && assetTypeCategory.equals("test")) {
								groupPath = "location_edited.info";
							}
							JsonObject groupValues = null;
							if (jsonData.has(groupPath))
								groupValues = (JsonObject) jsonData.get(groupPath);
							if (groupValues == null)
								groupValues = new JsonObject();
							groupValues.add(fieldName, jsonUISchema);
							jsonData.add(groupPath, groupValues);
						}

						else { // no grouppath found
							jsonData.add(fieldName, jsonUISchema);
						}
					} else if (fieldName.equals(VC.IS_REPLANT_POSSIBLE)) {
						// add param 'className' on field is_replanet_possible
						JsonObject classValue = new JsonObject();
						classValue.add("classNames", new JsonParser().parse("checkbox-annual-crops"));
						jsonData.add(fieldName, classValue);
						if (isExistingObject) {
							classValue.add("ui:readonly", new JsonParser().parse("true"));
							jsonData.add(fieldName, classValue);
						}
					}
				}
			}
			//
			if (table_name.equals(VC.DISASTER_CLAIM)) {
				JsonObject uiValue = new JsonObject();
				uiValue.add("ui:widget", new JsonParser().parse("hidden"));
				jsonData.add(VC.DC_LOCATION_OBJ_ID, uiValue);
				jsonData.add(VC.E_LOCATION_OBJ_ID, uiValue);
			}
			// result = jsonData.toString();
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_ui_schema),
					I18n.getText(VC.dala_success_get_ui_schema), jsonData);

		} catch (SvException e) {
			log4j.error("SvException in get_ui_schema : " + ((SvException) e).getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_user_ui_schema);
		} catch (Exception e) {
			log4j.error("Exception in get_ui_schema: ", e);
			return handleException(e, jrh, VC.dala_error_get_user_ui_schema);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
		// return Response.status(200).entity(result).build();
	}

	/**
	 * Helper method for creating dynamic Json Scnema for Cld Basic fields
	 * 
	 * @param assetTypeCategory
	 * @param svr
	 * @return
	 */
	public JsonObject getTableJSONSchemaCldBasic(String assetTypeCategory, SvReader svr) {
		JsonObject jData = new JsonObject();
		DbReader dbr = new DbReader();
		String secondTableName = VC.EMPTY_STRING;
		DbDataObject assetClaim = new DbDataObject();
		DbDataObject assetType = new DbDataObject();
		DbDataArray fieldsFromSecondTable = new DbDataArray();
		DbDataArray fieldsFromAssetClaim = new DbDataArray();
		DbDataArray fields = new DbDataArray();
		String assetTypeType = VC.EMPTY_STRING;
		String title = VC.EMPTY_STRING;
		JsonObject identification = new JsonObject();
		JsonObject disasterEffects = new JsonObject();
		JsonObject pricesAndCosts = new JsonObject();
		JsonObject mainPropObj = new JsonObject();
		Validations val = new Validations();
		List<String> listOfIdentificationObjects = new ArrayList<>(6);
		List<String> listOfDisasterEffectsObjects = new ArrayList<>(5);
		List<String> listOfPricesAndCostsObjects = new ArrayList<>(6);
		String localeId = getLocaleId(svr);
		try {
			if (assetTypeCategory.matches("\\d*") && !assetTypeCategory.equals("0")) {
				assetClaim = svr.getObjectById(Long.parseLong(assetTypeCategory),
						SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
				if (!Objects.isNull(assetClaim)) {
					assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
							SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
					if (!Objects.isNull(assetType)) {
						assetTypeCategory = assetType.getVal(VC.CATEGORY).toString();
						if (!assetTypeCategory.startsWith(VC.codeValue_6)) {
							assetTypeType = assetType.getVal(VC.TYPE).toString();
						}
						secondTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(), svr);
					}
				}
			}
			fields = dbr.findFieldList(VC.CLD_BASIC, assetTypeCategory, assetTypeType, svr);
			title = I18n.getText(getLocaleId(svr), "add_new_additional_details");
			if (!secondTableName.equals(VC.EMPTY_STRING)) {
				fieldsFromSecondTable = dbr.findFieldList(secondTableName, assetTypeCategory, assetTypeType, svr);
				if (!secondTableName.equals(VC.CLD_AQUACULTURE)) {
					for (DbDataObject dbo : fieldsFromSecondTable.getItems()) {
						fields.addDataItem(dbo);
					}
				}
			}
			fieldsFromAssetClaim = dbr.findFieldList(VC.ASSET_CLAIM, "cld", VC.EMPTY_STRING, svr);
			for (DbDataObject dbo : fieldsFromAssetClaim.getItems()) {
				fields.addDataItem(dbo);
			}
			jData.addProperty(VC.TITLE, title);
			jData.addProperty(VC.type, VC.OBJECT);
			initializeJsonsAndLists(identification, disasterEffects, pricesAndCosts, listOfIdentificationObjects,
					listOfDisasterEffectsObjects, listOfPricesAndCostsObjects, localeId);
			modifyListsAccordingFieldName(assetTypeCategory, svr, dbr, secondTableName, assetClaim, val,
					listOfIdentificationObjects, listOfDisasterEffectsObjects, listOfPricesAndCostsObjects, fields,
					assetType);
			dbr.fillReactiveJson(identification, listOfIdentificationObjects);
			dbr.fillReactiveJson(disasterEffects, listOfDisasterEffectsObjects);
			dbr.fillReactiveJson(pricesAndCosts, listOfPricesAndCostsObjects);

			if (!identification.get("properties").toString().equals(VC.EMPTY_JSON_OBJECT)) {
				mainPropObj.add("IDENTIFICATION", identification);
			}
			if (!disasterEffects.get("properties").toString().equals(VC.EMPTY_JSON_OBJECT)) {
				mainPropObj.add("DISASTER_EFFECTS", disasterEffects);
			}
			if (!pricesAndCosts.get("properties").toString().equals(VC.EMPTY_JSON_OBJECT)) {
				mainPropObj.add("PRICES_AND_COSTS", pricesAndCosts);
			}
			jData.add("properties", mainPropObj);
		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
		}
		return jData;
	}

	/**
	 * Helper method that set the field properties used in Json Schema cld basic
	 * 
	 * @param assetTypeCategory
	 * @param svr
	 * @param dbr
	 * @param secondTableName
	 * @param assetClaim
	 * @param val
	 * @param listOfIdentificationObjects
	 * @param listOfDisasterEffectsObjects
	 * @param listOfPricesAndCostsObjects
	 * @param fields
	 */
	public void modifyListsAccordingFieldName(String assetTypeCategory, SvReader svr, DbReader dbr,
			String secondTableName, DbDataObject assetClaim, Validations val, List<String> listOfIdentificationObjects,
			List<String> listOfDisasterEffectsObjects, List<String> listOfPricesAndCostsObjects, DbDataArray fields,
			DbDataObject assetType) {
		String fieldName = VC.EMPTY_STRING;
		String fieldLabelCode = VC.EMPTY_STRING;
		String fieldTitle = VC.EMPTY_STRING;
		for (DbDataObject field : fields.getItems()) {
			fieldName = field.getVal(VC.FIELD_NAME).toString();
			if (!val.checkValsForFields(fieldName, assetClaim, secondTableName, assetType))
				continue;
			fieldLabelCode = field.getVal(VC.LABEL_CODE).toString();
			fieldTitle = dbr.checkTitleForJsonSchema(fieldLabelCode, assetTypeCategory, getLocaleId(svr), svr);

			switch (fieldName) {
			case VC.LOCATION:
				listOfIdentificationObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "string" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.UNITS_BEFORE:
				listOfIdentificationObjects.set(3, fieldTitle + VC.CUSTOM_SEPARATOR + "integer" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.DESTROYED_UNITS:
				listOfIdentificationObjects.set(4, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.DAMAGED_UNITS:
				listOfIdentificationObjects.set(5, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.DAYS_REDUCED_CAPTURE:
				listOfDisasterEffectsObjects.set(0, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.C_DESTROYED_UNITS:
				if (!secondTableName.equals(VC.CLD_FISHERY)) {
					listOfDisasterEffectsObjects.set(0, fieldTitle + VC.CUSTOM_SEPARATOR + "number"
							+ VC.CUSTOM_SEPARATOR + fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				}
				break;
			case VC.BROODSTOCK_UNITS_LOST:
				listOfDisasterEffectsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.C_DAMAGED_UNITS:
				if (secondTableName.equals(VC.CLD_AQUACULTURE)) {
					listOfDisasterEffectsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number"
							+ VC.CUSTOM_SEPARATOR + fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				} else {
					listOfDisasterEffectsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number"
							+ VC.CUSTOM_SEPARATOR + fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				}
				break;
			case VC.YRS_UNTIL_PRODUCTIVE:
				listOfDisasterEffectsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.TIME_UNITS_FUTURE:
				listOfDisasterEffectsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.IS_REPLANT_POSSIBLE:
				listOfDisasterEffectsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "boolean" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.YIELD_REDUCTION:
				if (secondTableName.equals(VC.CLD_CROPS_PERENNIAL) || secondTableName.equals(VC.CLD_CROPS_ANNUAL)
						|| secondTableName.equals(VC.CLD_AQUACULTURE)) {
					listOfDisasterEffectsObjects.add(3, fieldTitle + VC.CUSTOM_SEPARATOR + "number"
							+ VC.CUSTOM_SEPARATOR + fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				} else if (secondTableName.equals(VC.CLD_LIVESTOCK)) {
					listOfDisasterEffectsObjects.add(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number"
							+ VC.CUSTOM_SEPARATOR + fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				} else if (secondTableName.equals(VC.CLD_FISHERY)) {
					listOfDisasterEffectsObjects.add(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number"
							+ VC.CUSTOM_SEPARATOR + fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				}
				break;
			case VC.FUTURE_REDUCT_AVG:
				listOfDisasterEffectsObjects.add(3, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.YRS_UNTIL_RECOVER:
				listOfDisasterEffectsObjects.set(4, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.REPLACEMENT_COST:
				if (secondTableName.equals(VC.CLD_ITEMS)) {
					listOfPricesAndCostsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
							+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				} else {
					listOfPricesAndCostsObjects.set(0, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
							+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				}
				break;
			case VC.REPAIR_COST:
				listOfPricesAndCostsObjects.set(0, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.RETURN_REVENUE:
				listOfPricesAndCostsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.RECOVERY_COST:
				if (secondTableName.equals(VC.CLD_AQUACULTURE)) {
					listOfPricesAndCostsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
							+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				} else {
					listOfPricesAndCostsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
							+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				}
				break;
			case VC.STD_ANNUAL_INCOME:
				if (secondTableName.equals(VC.CLD_AQUACULTURE)) {
					listOfPricesAndCostsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
							+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				} else {
					listOfPricesAndCostsObjects.set(3, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
							+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				}
				break;
			case VC.AFFECTED_AREA:
				listOfPricesAndCostsObjects.set(0, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.DECREASE_SHARE:
				listOfPricesAndCostsObjects.set(0, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.REPLANTING_INDEX:
				listOfPricesAndCostsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.REPLANTING_INDEX_COST:
				listOfPricesAndCostsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.HARVEST_VALUE:
				listOfPricesAndCostsObjects.set(2, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			case VC.YEARS_OF_REDUCTION:
				listOfPricesAndCostsObjects.set(1, fieldTitle + VC.CUSTOM_SEPARATOR + "number" + VC.CUSTOM_SEPARATOR
						+ fieldLabelCode.split(VC.DOT_SEPARATOR)[1].toUpperCase());
				break;
			}
		}
	}

	/**
	 * Helper method that initializes json objects and lists
	 * 
	 * @param identification
	 * @param disasterEffects
	 * @param pricesAndCosts
	 * @param listOfIdentificationObjects
	 * @param listOfDisasterEffectsObjects
	 * @param listOfPricesAndCostsObjects
	 * @param localeId
	 */
	public void initializeJsonsAndLists(JsonObject identification, JsonObject disasterEffects,
			JsonObject pricesAndCosts, List<String> listOfIdentificationObjects,
			List<String> listOfDisasterEffectsObjects, List<String> listOfPricesAndCostsObjects, String localeId) {
		identification.addProperty("type", "object");
		identification.addProperty("title", I18n.getText(localeId, "asset_claim.identification"));
		disasterEffects.addProperty("type", "object");
		disasterEffects.addProperty("title", I18n.getText(localeId, "asset_claim.disaster_effects"));
		pricesAndCosts.addProperty("type", "object");
		pricesAndCosts.addProperty("title", I18n.getText(localeId, "asset_claim.prices_costs"));
		for (int i = 0; i < 6; ++i) {
			listOfIdentificationObjects.add(i, VC.EMPTY_STRING);
		}
		for (int i = 0; i < 5; ++i) {
			listOfDisasterEffectsObjects.add(i, VC.EMPTY_STRING);
		}
		for (int i = 0; i < 6; ++i) {
			listOfPricesAndCostsObjects.add(i, VC.EMPTY_STRING);
		}
	}

	/**
	 * Helper method that gets the form data for reactive Json schemas
	 * 
	 * @param tableNames
	 * @param tables
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonObject getTableFormDataReactiveCldBasic(List<String> tableNames, DbDataArray tables, SvReader svr)
			throws SvException {
		Boolean isSvarogSystemField;
		JsonObject temp;
		String fieldType;
		String fieldName;
		JsonObject jsonData = new JsonObject();
		JsonObject assetClaimLocationInfo = new JsonObject();
		JsonObject identification = new JsonObject();
		JsonObject disasterEffects = new JsonObject();
		JsonObject pricesAndCosts = new JsonObject();
		JsonObject damagedDestroytedUnits = new JsonObject();
		DbDataArray tableFields = new DbDataArray();
		Long tmpL = 0L;
		Boolean initPkid = false;
		for (int i = 0; i < tables.size(); i++) {
			DbDataObject dbo = tables.get(i);
			String table_name = tableNames.get(i);
			tableFields = svr.getObjectsByParentId(findTableType(table_name), svCONST.OBJECT_TYPE_FIELD, null, 0, 0,
					VC.SORT_ORDER);
			for (DbDataObject tempField : tableFields.getItems()) {
				isSvarogSystemField = false;
				temp = new JsonObject();
				fieldType = tempField.getVal(VC.FIELD_TYPE).toString();
				fieldName = tempField.getVal(VC.FIELD_NAME).toString();
				switch (fieldName) {
				case VC.PKID:
					if (initPkid) {
						continue;
					}
					tmpL = dbo.getPkid();
					jsonData.addProperty(fieldName, tmpL);
					isSvarogSystemField = true;
					initPkid = true;
					break;
				case VC.OBJECT_TYPE:
					tmpL = dbo.getObjectType();
					jsonData.addProperty(fieldName, tmpL);
					isSvarogSystemField = true;
					break;
				case VC.OBJECT_ID:
					tmpL = dbo.getObjectId();
					jsonData.addProperty(fieldName, tmpL);
					isSvarogSystemField = true;
					break;
				case VC.PARENT_ID:
					tmpL = dbo.getParentId();
					jsonData.addProperty(fieldName, tmpL);
					isSvarogSystemField = false;
					break;
				case VC.ASSET_TYPE_ID:
				case VC.CLD_OBJECT_ID:
				case VC.UNITS_BEFORE:
				case VC.REPLANTED_INCOME:
				case VC.SUBSECTOR:
				case VC.CLD_ID:
				case VC.PROPERTY_NAME:
				case VC.UNIT:
					temp = jsonData;
					break;
				case VC.LOCATION:
				case VC.CADASTRAL_MUNIC:
				case VC.CADASTRAL_DIVISION:
				case VC.CADASTRAL_PARCEL:
				case VC.LATITUDE:
				case VC.LONGITUDE:
				case VC.LOCATION_OBJ_ID:
					temp = assetClaimLocationInfo;
					break;
				case VC.COMMODITY_OR_ASSET:
				case VC.NOTE:
					temp = identification;
					break;
				case VC.C_DAMAGED_UNITS:
					temp = disasterEffects;
					break;
				case VC.C_DESTROYED_UNITS:
				case VC.IS_REPLANT_POSSIBLE:
				case VC.YIELD_REDUCTION:
				case VC.YRS_UNTIL_PRODUCTIVE:
				case VC.YRS_UNTIL_RECOVER:
					// case VC.BROODSTOCK_UNITS_LOST:
				case VC.DAYS_REDUCED_CAPTURE:
				case VC.TIME_UNITS_FUTURE:
				case VC.FUTURE_REDUCT_AVG:
					temp = disasterEffects;
					break;
				case VC.REPLACEMENT_COST:
				case VC.RETURN_REVENUE:
				case VC.RECOVERY_COST:
				case VC.REPAIR_COST:
				case VC.STD_INCOME_PER_UNIT:
				case VC.STD_ANNUAL_INCOME:
				case VC.AFFECTED_AREA:
				case VC.DECREASE_SHARE:
				case VC.REPLANTING_INDEX:
				case VC.REPLANTING_INDEX_COST:
				case VC.HARVEST_VALUE:
				case VC.YEARS_OF_REDUCTION:
					temp = pricesAndCosts;
					break;
				case VC.DAMAGED_UNITS:
				case VC.DESTROYED_UNITS:
					temp = damagedDestroytedUnits;
					break;
				}
				if (!isSvarogSystemField) {
					if (fieldType.equals(VC.NUMERIC)) {
						Long scale = (Long) tempField.getVal(VC.FIELD_SCALE);
						if (scale == null || scale <= 0) {
							if (dbo.getVal(fieldName) != null) {
								tmpL = Long.valueOf(dbo.getVal(fieldName).toString());
								if (tmpL != null)
									temp.addProperty(fieldName, tmpL);
							}
						} else {
							if (dbo.getVal(fieldName) != null) {
								Double tmpD = Double.valueOf(dbo.getVal(fieldName).toString());
								if (tmpD != null) {
									if (fieldName.equals(VC.STD_ANNUAL_INCOME)) {
										temp.addProperty(VC.STD_INCOME_PER_UNIT, tmpD);
									} else {
										temp.addProperty(fieldName, tmpD);
									}
								}

							}
						}
					} else if (fieldType.equals(VC.NVARCHAR)) {
						if (dbo.getVal(fieldName) != null) {
							temp.addProperty(fieldName, dbo.getVal(fieldName).toString());
						}

					} else {
						if (dbo.getVal(fieldName) != null) {
							Boolean tmpB = (Boolean) dbo.getVal(fieldName);
							if (tmpB != null)
								temp.addProperty(fieldName, tmpB);
						}
					}
				}
			}
		}
		jsonData.add("asset_claim_location_info", assetClaimLocationInfo);
		jsonData.add("damaged_destroyed_units", damagedDestroytedUnits);
		jsonData.add("IDENTIFICATION", identification);
		jsonData.add("DISASTER_EFFECTS", disasterEffects);
		jsonData.add("PRICES_AND_COSTS", pricesAndCosts);
		return jsonData;
	}

	/**
	 * Custom getTableJSONSchema web service for table Entity, Asset Type
	 */
	@Path("/getTableJSONSchema/{sessionId}/{table_name}/{type}")
	@GET
	@Produces("application/json")
	public Response getTableJSONSchema(@PathParam("sessionId") String sessionId,
			@PathParam("table_name") String table_name, @PathParam("type") String assetTypeCategory,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonObject jData = new JsonObject();
		DbReader dbr = new DbReader();
		Gson gson = new Gson();
		Boolean proceed = true;
		try (SvReader svr = new SvReader(sessionId); SvParameter svp = new SvParameter(svr);) {
			String locale = getLocaleId(svr);
			ArrayList<String> listRequired = new ArrayList<>();
			HashMap<String, String> listRequiredWithLink = new HashMap<>();
			Set<String> set1 = new LinkedHashSet<>();
			String title = VC.EMPTY_STRING;
			String subsector = VC.EMPTY_STRING;
			String secondTableName = VC.EMPTY_STRING;
			String assetTypeType = VC.EMPTY_STRING;
			boolean disasterClaimFormInDisaster = false;
			DbDataObject assetClaim = new DbDataObject();
			DbDataObject assetType = new DbDataObject();
			String assetTypeCategoryInit = assetTypeCategory;
			if (table_name.equals(VC.CLD_BASIC) || table_name.equals(VC.ASSET_CLAIM)) {
				if (Objects.isNull(assetTypeCategory) || assetTypeCategory.equals("0")
						|| assetTypeCategory.equals("null")) {
					assetTypeCategory = "0";
				} else if (assetTypeCategory.matches("\\d*")) {
					assetClaim = svr.getObjectById(Long.parseLong(assetTypeCategory),
							SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
					if (!Objects.isNull(assetClaim)) {
						assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
								SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
						if (!Objects.isNull(assetType)) {
							assetTypeCategory = assetType.getVal(VC.CATEGORY).toString();
							if (!assetTypeCategory.startsWith(VC.codeValue_6)) {
								assetTypeType = assetType.getVal(VC.TYPE).toString();
							}
							secondTableName = dbr.findAdditionalTableName(assetTypeCategory, svr);
							if (table_name.equals(VC.CLD_BASIC)) {
								proceed = false;
							}
						}
					}
				}
			} else if (table_name.equals(VC.DISASTER_CLAIM)) {
				if (assetTypeCategory.contains("-")) {
					String[] parts = assetTypeCategory.split("-");
					if (parts.length == 2) {
						if (parts[0].equals("disaster")) {
							assetTypeCategory = parts[1];
							disasterClaimFormInDisaster = true;
						}
					}
				}
			}
			if (!proceed) {
				jData = getTableJSONSchemaCldBasic(assetTypeCategoryInit, svr);
			} else {
				DbDataArray fields = dbr.findFieldList(table_name, assetTypeCategory, assetTypeType, svr);
				ArrayList<String> moreMandatoryFields = dbr.findMoreMandatoryFields(table_name, assetTypeCategory, svr);

				// cases for form title
				switch (table_name) {
				case VC.DISASTER_CLAIM:
					title = I18n.getText(getLocaleId(svr), "add_new_disaster_claim");
					switch (assetTypeCategory) {
					case VC.legal:
					case VC.physical:
						DbDataArray dba2 = dbr.findFieldList(VC.ENTITY, assetTypeCategory, assetTypeType, svr);
						for (DbDataObject dbo : dba2.getItems()) {
							fields.addDataItem(dbo);
						}
						break;
					case VC.existing_legal:
					case VC.existing_physical:
						DbDataArray fieldFromSecondTable = dbr.findFieldList(VC.ENTITY, assetTypeCategory,
								assetTypeType, svr);
						for (DbDataObject dbo : fieldFromSecondTable.getItems()) {
							if (dbo.getVal(VC.FIELD_NAME).equals(VC.ENTITY_NAME)) {
								fields.addDataItem(dbo);
							}
						}
						break;
					default:
						break;
					}
					break;
				case VC.ENTITY:
					title = I18n.getText(getLocaleId(svr), "add_new_entity");
					break;
				case VC.ASSET_TYPE:
					title = I18n.getText(getLocaleId(svr), "add_new_item");
					break;
				case VC.ASSET_CLAIM:
					// ignore param type
					title = I18n.getText(getLocaleId(svr), "add_new_claim_item");
					if (!assetTypeCategory.equals(VC.codeValue_0)) {
						subsector = assetType.getVal(VC.SUBSECTOR).toString();
					}
					fields = dbr.findFieldList(VC.ASSET_CLAIM, subsector, assetTypeCategory, svr);
					break;
				case VC.DISASTER:
					title = I18n.getText(getLocaleId(svr), "add_new_disaster");
					break;
				case VC.CLD_BASIC:
					title = I18n.getText(getLocaleId(svr), "add_new_additional_details");
					if (!secondTableName.equals(VC.EMPTY_STRING)) {
						DbDataArray fieldsFromSecondTable = dbr.findFieldList(secondTableName, assetTypeCategory,
								assetTypeType, svr);
						for (DbDataObject dbo : fieldsFromSecondTable.getItems()) {
							fields.addDataItem(dbo);
						}
					}
					DbDataArray dba2 = dbr.findFieldList(VC.ASSET_CLAIM, "cld", null, svr);
					for (DbDataObject dbo : dba2.getItems()) {
						fields.addDataItem(dbo);
					}
					break;
				case VC.LOCATION:
					title = I18n.getText(getLocaleId(svr), "add_new_location");
					break;
				default:
					title = I18n.getText(getLocaleId(svr),
							SvCore.getDbtByName(table_name).getVal(VC.LABEL_CODE).toString());
					break;
				}

				jData.addProperty(VC.TITLE, title);
				jData.addProperty(VC.type, VC.OBJECT);
				JsonObject jFields = new JsonObject();
				JsonObject jDependencies = new JsonObject();

				for (DbDataObject tempDboField : fields.getItems()) {
					String tmpField = tempDboField.getVal(VC.FIELD_NAME).toString();
					// case for codelist subsector
					String typeCase = null;
					if (tmpField.equals(VC.SUBSECTOR)) {
						typeCase = assetTypeCategory;
					}

					// cases for field name; key
					String customFieldName = VC.EMPTY_STRING;
					if (tmpField.equals(VC.LOCATION)) {
						if (table_name.equals(VC.DISASTER_CLAIM)) {
							if (tempDboField.getVal(VC.LABEL_CODE).toString().equals("entity.location")) {
								customFieldName = VC.E_LOCATION;
							} else if (tempDboField.getVal(VC.LABEL_CODE).toString()
									.equals("disaster_claim.location")) {
								if (disasterClaimFormInDisaster) {
									customFieldName = VC.DC_LOCATION;
								}
							}
						}
					} else if (tmpField.equals(VC.LOCATION_OBJ_ID)) {
						if (table_name.equals(VC.DISASTER_CLAIM)) {
							if (tempDboField.getVal(VC.LABEL_CODE).toString().equals("entity.location")) {
								customFieldName = VC.E_LOCATION_OBJ_ID;
							} else if (tempDboField.getVal(VC.LABEL_CODE).toString()
									.equals("disaster_claim.location")) {
								if (disasterClaimFormInDisaster) {
									customFieldName = VC.DC_LOCATION_OBJ_ID;
								}
							}
						}
					} else if (disasterClaimFormInDisaster
							&& tempDboField.getVal(VC.LABEL_CODE).toString().equals("entity.name")) {
						customFieldName = VC.E_NAME;
					} else if (tmpField.equals(VC.LEVEL) && table_name.equals(VC.LOCATION)) {
						customFieldName = VC.CUSTOM_NAME;
					}

					if (processField(tmpField)) {
						JsonObject jsonreactGUI = getReactGuiDataByField(tempDboField);
						JsonObject jLeaf = new JsonObject();

						if (!table_name.equals(VC.ASSET_CLAIM)) {
							if (("false").equalsIgnoreCase(tempDboField.getVal(VC.ISNULL).toString())
									|| moreMandatoryFields.contains(tempDboField.getVal(VC.FIELD_NAME))) {
								if (tempDboField.getVal(VC.REFERENTIAL_TABLE) == null) {
									if (!customFieldName.equals(VC.EMPTY_STRING)) {
										listRequired.add(customFieldName);
									} else {
										listRequired.add(tmpField);
									}
									if (jsonreactGUI != null && jsonreactGUI.has(VC.GROUPPATH)) {
										String pathString = jsonreactGUI.get(VC.GROUPPATH).getAsString();
										set1.add(pathString);
										listRequiredWithLink.put(tmpField, pathString);
									}
								}
							}
						}
						Boolean createField = true;
						if (jsonreactGUI != null && jsonreactGUI.has(VC.IDDEPENDENTFIELD)) {
							createField = false;
						}
						if (createField) {
							// cases for field title
							String fieldTitle = VC.EMPTY_STRING;
							switch (table_name) {
							case VC.DISASTER_CLAIM:
								if (disasterClaimFormInDisaster && tempDboField.getVal(VC.LABEL_CODE).toString()
										.equals("disaster_claim.location")) {
									fieldTitle = I18n.getText(getLocaleId(svr), "disaster_claim.dc_location");
								} else {
									switch (assetTypeCategory) {
									case VC.legal:
									case VC.physical:
										if (assetTypeCategory.equals(VC.legal)
												&& tempDboField.getVal(VC.FIELD_NAME).equals(VC.BIRTH_DATE)) {
											fieldTitle = I18n.getText(getLocaleId(svr),
													"entity.type.establishment_date");
										} else if (tempDboField.getVal(VC.LABEL_CODE).toString()
												.equals("entity.location")) {
											fieldTitle = I18n.getText(getLocaleId(svr), "entity.entity_location");
										} else if (tempDboField.getVal(VC.FIELD_NAME).equals(VC.ENTITY_NAME)) {
											fieldTitle = I18n.getText(getLocaleId(svr), "entity.entity_name");
										} else {
											fieldTitle = I18n.getText(getLocaleId(svr),
													tempDboField.getVal(VC.LABEL_CODE).toString());
										}
										break;
									case VC.existing_legal:
									case VC.existing_physical:
										if (tempDboField.getVal(VC.FIELD_NAME).equals(VC.ENTITY_NAME)) {
											fieldTitle = I18n.getText(getLocaleId(svr), "entity.general");
										} else {
											fieldTitle = I18n.getText(getLocaleId(svr),
													tempDboField.getVal(VC.LABEL_CODE).toString());
										}
										break;
									default:
										fieldTitle = I18n.getText(getLocaleId(svr),
												tempDboField.getVal(VC.LABEL_CODE).toString());
										break;
									}
								}
								break;
							case VC.ENTITY:
								switch (assetTypeCategory) {
								case VC.legal:
									if (tempDboField.getVal(VC.FIELD_NAME).equals(VC.BIRTH_DATE)) {
										fieldTitle = I18n.getText(getLocaleId(svr), "entity.type.establishment_date");
									} else {
										fieldTitle = I18n.getText(getLocaleId(svr),
												tempDboField.getVal(VC.LABEL_CODE).toString());
									}
									break;
								default:
									fieldTitle = I18n.getText(getLocaleId(svr),
											tempDboField.getVal(VC.LABEL_CODE).toString());
									break;
								}
								break;
							case VC.LOCATION:
								if (tempDboField.getVal(VC.FIELD_NAME).equals(VC.LEVEL)) {
									fieldTitle = I18n.getText(getLocaleId(svr), "location.custom_name");
								} else {
									fieldTitle = I18n.getText(getLocaleId(svr),
											tempDboField.getVal(VC.LABEL_CODE).toString());
								}
								break;
							default:
								fieldTitle = I18n.getText(getLocaleId(svr),
										tempDboField.getVal(VC.LABEL_CODE).toString());
								break;
							}
							if (!tempDboField.getAsString(VC.LABEL_CODE).equals("location.level_6")) {
								jLeaf = addFieldTypeToJsonObject(tempDboField, jLeaf, true);
								jLeaf.addProperty(VC.TITLE, fieldTitle);
								if (VC.NVARCHAR.equals(tempDboField.getVal(VC.FIELD_TYPE).toString())
										&& ((Long) tempDboField.getVal(VC.FIELD_SIZE)) != null
										&& ((Long) tempDboField.getVal(VC.FIELD_SIZE)) > 0)
									jLeaf.addProperty("maxLength", (Long) tempDboField.getVal(VC.FIELD_SIZE));
								if (jsonreactGUI != null && jsonreactGUI.has("minLength"))
									jLeaf.addProperty("minLength", jsonreactGUI.get("minLength").getAsNumber());
								if (jsonreactGUI != null && jsonreactGUI.has("maxLength"))
									jLeaf.addProperty("maxLength", jsonreactGUI.get("maxLength").getAsLong());
								if (VC.NUMERIC.equals(tempDboField.getVal(VC.FIELD_TYPE).toString()))
									if (jsonreactGUI != null && jsonreactGUI.has("maximum")) {
										if (jsonreactGUI.get("maximum") != null
												&& !jsonreactGUI.get("maximum").getAsString().trim().equals("")) {
											jLeaf.addProperty("maximum", jsonreactGUI.get("maximum").getAsLong());
										}
									} else {
										jLeaf.addProperty("maximum", 999999999999999L);
									}

								// case for custom field in table location
								if (!customFieldName.equals(VC.CUSTOM_NAME)) {
									jLeaf = prepareFormJsonCodeList1(tempDboField, jLeaf, typeCase, svr);
								} else {
									jLeaf.addProperty("maxLength", 100L);
								}
								jFields = prepareFormJsonGroup(tempDboField, customFieldName, jFields, assetType, jLeaf,
										table_name, locale);
							} else {
								jDependencies = prepareFormJsonDependentDropDown(tempDboField, jDependencies, jFields,
										svr);
							}
						}
					}
				}
				jData.add(VC.PROPERTIES, jFields);
				jData.add(VC.DEPENDENCIES, jDependencies);

				if (!listRequired.isEmpty()) {
					Iterator itr = set1.iterator();
					while (itr.hasNext()) {
						ArrayList<String> listPathRequired = new ArrayList<>();
						String vPath = itr.next().toString();
						itr.remove();
						Iterator<Entry<String, String>> it = listRequiredWithLink.entrySet().iterator();
						while (it.hasNext()) {
							Entry<String, String> pair = it.next();
							String tmpStr1 = pair.getValue();
							if (vPath.equals(tmpStr1)) {
								it.remove();
								listPathRequired.add(pair.getKey());
								String tmpStr2 = pair.getKey();
								for (int k = 0; k < listRequired.size(); k++)
									if (tmpStr2.equals(listRequired.get(k)))
										listRequired.remove(k);
							}
						}
						JsonElement element1 = gson.toJsonTree(listPathRequired, new TypeToken<List<String>>() {
						}.getType());
						JsonObject tmpData = (JsonObject) jData.get(VC.PROPERTIES);
						JsonObject tmpData1 = (JsonObject) tmpData.get(vPath);
						tmpData1.add(VC.REQUIRED, element1);
						tmpData.add(vPath, tmpData1);
						jData.add(VC.PROPERTIES, tmpData);
					}
					JsonElement element = gson.toJsonTree(listRequired, new TypeToken<List<String>>() {
					}.getType());
					if (element.isJsonArray()) {
						jData.add(VC.REQUIRED, element);
					}
				}
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_table_json_schema),
					I18n.getText(VC.dala_success_get_table_json_schema), jData);
		} catch (

		SvException e) {
			log4j.error(e.getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_table_json_schema);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Custom ws getTableFieldList
	 * 
	 * @param sessionId
	 * @param table_name
	 * @param assetTypeCategory
	 * @param httpRequest
	 * @return
	 */
	@Path("/getTableFieldList/{session_id}/{table_name}/{type}")
	@GET
	@Produces("application/json")
	public Response getTableFieldList(@PathParam("session_id") String sessionId,
			@PathParam("table_name") String table_name, @PathParam("type") String assetTypeCategory,
			@Context HttpServletRequest httpRequest) {
		/*
		 * we try to find all the fields in the table, we generate the configuration for
		 * all svarog fields and all not svarog fields
		 */
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = new DbReader();
		JsonArray jArray = new JsonArray();
		DbDataObject assetClaim;
		DbDataObject assetType;
		try (SvReader svr = new SvReader(sessionId);) {
			String secondTableName = VC.EMPTY_STRING;
			String assetTypeType = VC.EMPTY_STRING;
			if (table_name.equals(VC.CLD_BASIC)) {
				if (assetTypeCategory.matches("\\d*")) {
					assetClaim = svr.getObjectById(Long.parseLong(assetTypeCategory),
							SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
					if (!Objects.isNull(assetClaim)) {
						assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
								SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
						if (!Objects.isNull(assetType)) {
							assetTypeCategory = assetType.getVal(VC.CATEGORY).toString();
							if (assetTypeCategory.equals(VC.codeValue_31)) {
								assetTypeType = assetType.getVal(VC.TYPE).toString();
							}
							if (assetTypeCategory.equals(VC.codeValue_41)) {
								assetTypeType = assetType.getVal(VC.TYPE).toString();
							}
							secondTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(),
									svr);
						}
					}
				}
			} else if (table_name.equals(VC.DAL)) {
				if (assetTypeCategory.equals(VC.report)) {
					secondTableName = VC.DISASTER;
				}
			}
			DbDataArray typetoGet = dbr.findFieldList(table_name, assetTypeCategory, assetTypeType, svr);
			if (!secondTableName.equals(VC.EMPTY_STRING)) {
				DbDataArray fieldsFromSecondTable = dbr.findFieldList(secondTableName, assetTypeCategory, assetTypeType,
						svr);
				for (DbDataObject dbo : fieldsFromSecondTable.getItems()) {
					typetoGet.addDataItem(dbo);
				}
			}

			if (!(table_name.equals(VC.DAL) && assetTypeCategory.equals(VC.report))) {
				if (!typetoGet.getItems().isEmpty()) {
					JsonArray tmpJArray = prepareSvarogFields1(table_name, svr);
					for (int i = 0; i < tmpJArray.size(); i++) {
						jArray.add((JsonObject) tmpJArray.get(i));
					}
				}
			}

			DbDataObject tempDboField = null;
			for (int i = 0; i < typetoGet.getItems().size(); i++) {
				tempDboField = typetoGet.getItems().get(i);
				String tmpField = tempDboField.getVal(VC.FIELD_NAME).toString();
				if (processField(tmpField)) {
					JsonObject tryObject = prepareObjectField1(table_name, assetTypeCategory, tempDboField, svr);
					if (tryObject.toString().length() > 5)
						jArray.add(tryObject);
					if (tmpField.equals(VC.LABEL_CODE)) {
						JsonObject tmpJsonObj = (new Gson()).fromJson(tryObject, JsonObject.class);
						tmpJsonObj.addProperty("key", "FIELD." + tryObject.get("key").getAsString());
						tmpJsonObj.addProperty(VC.FIELD_NAME, "FIELD." + tryObject.get(VC.FIELD_NAME).getAsString());
						tmpJsonObj.addProperty("name", I18n.getText(getLocaleId(svr),
								"field." + tempDboField.getVal(VC.LABEL_CODE).toString()));
						tmpJsonObj.addProperty("editable", false);
						jArray.add(tmpJsonObj);
					}
					if (tempDboField.getVal(VC.REFERENTIAL_TABLE) != null) {
						JsonObject jsonObj = null;
						JsonObject jsonreactGUI = null;
						if (tempDboField.getVal(VC.GUI_METADATA) != null)
							jsonObj = (new Gson()).fromJson(tempDboField.getVal(VC.GUI_METADATA).toString(),
									JsonObject.class);
						if (jsonObj != null && jsonObj.has(VC.REACT))
							jsonreactGUI = (JsonObject) jsonObj.get(VC.REACT);
						if (jsonreactGUI.has(VC.DENORMALIZED_MNEMONIC) && (!jsonreactGUI.has("denormalizeVisible")
								|| jsonreactGUI.get("denormalizeVisible").getAsBoolean())) {
							DbDataObject denormalizedField = findField(
									tempDboField.getVal(VC.REFERENTIAL_TABLE).toString(),
									jsonreactGUI.get(VC.DENORMALIZED_MNEMONIC).getAsString(), svr);
							tryObject = prepareObjectField1(tempDboField.getVal(VC.REFERENTIAL_TABLE).toString(),
									assetTypeCategory, denormalizedField, svr);
							if (tryObject.toString().length() > 5)
								jArray.add(tryObject);
						}
					}
				}
			}
			if (table_name.equals(VC.CURRENCY)) {
				JsonArray sorted = new JsonArray();
				List<String> fields = Arrays.asList("CURRENCY.DT_INSERT", "CURRENCY.CURRENCY_CODE", "CURRENCY.USER_ID",
						"CURRENCY.REASON");
				JsonObject obj = new JsonObject();
				int index = 0;
				for (String field : fields) {
					for (int i = 0; i < fields.size() + 1; i++) {
						// ignore extra field Status
						obj = (JsonObject) jArray.get(i);
						if (obj.get("key").getAsString().equals(field)) {
							index = i;
							break;
						}
					}
					sorted.add((JsonObject) jArray.get(index));
				}
				jArray = sorted;
			}

		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_field_list_custom);
		}
		return Response.status(200).entity(jArray.toString()).build();
	}

	/**
	 * WS that returns all custom field lists for table name
	 * 
	 * @param sessionId
	 * @param tableName
	 * @param type
	 * @param httpRequest
	 * @return
	 */
	@Path("/getTableFieldListCustom/{session_id}/{tableName}/{type}")
	@GET
	@Produces("application/json")
	public Response getTableFieldListCustom(@PathParam("session_id") String sessionId,
			@PathParam("tableName") String tableName, @PathParam("type") String entity_type,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = null;
		HelperMethods help = null;
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId);) {
			jArray = new JsonArray();
			help = new HelperMethods();
			locale = getLocaleId(svr);
			switch (tableName) {
			case VC.SVAROG_ORG_UNITS:
				jArray = help.prepareFieldListForOrgUntis(tableName, locale);
				break;
			case VC.ENTITY:
				if (entity_type.equals(VC.physical)) {
					jArray = help.prepareJsonForPhysicalEntity(tableName, locale);
				} else {
					jArray = help.prepareJsonForLegalEntity(tableName, locale);
				}
				break;
			case VC.SVAROG_USER_GROUPS:
				jArray = help.prepareFieldListForUserGroups(tableName, locale);
				break;
			case VC.SVAROG_USERS:
				jArray = help.prepareFieldListForUsers(tableName, locale);
				break;
			case VC.LOCATION:
				jArray = help.prepareFieldListForLocation(tableName, locale);
				break;
			case VC.DISASTER:
				jArray = help.prepareFieldLIstForDisaster(tableName, locale);
				break;
			case VC.DL_CUMULATIVE:
				jArray = help.prepareFieldListForDlCumulative(tableName, locale);
				break;
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_field_list_custom);
		}
		return Response.status(200).entity(jArray.toString()).build();
	}

	/**
	 * Web service (very similar to getObjectbyID) to get one record from one table
	 * so it can be easy displayed in the custom Forms and then edited and saved,
	 * the point of pulling the record again is to fill the data automagic and get
	 * new PKID
	 * 
	 * 
	 * @param sessionId  Session ID (SID) of the web communication between browser
	 *                   and web server
	 * @param object_id  Long object ID of the record that we want to read
	 * @param table_name String table name or table ID for which we want to to get
	 *                   the record from
	 * 
	 * @return Json string with UI json for all fields in the table
	 */
	@Path("/getTableFormData/{sessionId}/{object_id}/{table_name}")
	@POST
	@Produces("application/json")
	public Response getTableFormData(@PathParam("sessionId") String sessionId, @PathParam("object_id") Long objectid,
			@PathParam("table_name") String tableName, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonObject jsonData = new JsonObject();
		DbDataObject reqObject = null;
		DbDataObject assetType = new DbDataObject();
		DbDataArray tables = new DbDataArray();
		DbReader dbr = new DbReader();
		try (SvReader svr = new SvReader(sessionId); SvParameter svp = new SvParameter(svr);) {
			svr.setIncludeGeometries(true);
			List<String> tableNames = new ArrayList<>();
			DbDataArray typetoGet = new DbDataArray();
			Long tableID = findTableType(tableName);
			reqObject = svr.getObjectById(objectid, tableID, null);
			tables.addDataItem(reqObject);
			tableNames.add(tableName);
			Boolean proceed = true;
			if (objectid != 0) {
				if (tableName.equals(VC.CLD_BASIC)) {
					String assetClaimId = VC.EMPTY_STRING;
					if (formVals != null && formVals.containsKey(VC.ASSET_CLAIM_ID)) {
						assetClaimId = formVals.get(VC.ASSET_CLAIM_ID).get(0);
					}
					if (!assetClaimId.equals(VC.EMPTY_STRING)) {
						DbDataObject assetClaim = svr.getObjectById(Long.parseLong(assetClaimId),
								SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
						tables.addDataItem(assetClaim);
						tableNames.add(VC.ASSET_CLAIM);
					}
					assetType = svr.getObjectById(Long.parseLong(reqObject.getVal(VC.ASSET_TYPE_ID).toString()),
							SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
					if (!Objects.isNull(assetType)) {
						DbDataObject additional_cld = null;
						String additionalTableName = dbr
								.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(), svr);
						if (!additionalTableName.equals(VC.EMPTY_STRING)) {
							DbDataArray childs = svr.getObjectsByParentId(reqObject.getObjectId(),
									SvReader.getTypeIdByName(additionalTableName), null);
							if (!childs.isEmpty()) {
								additional_cld = childs.get(0);
								tables.addDataItem(additional_cld);
								tableNames.add(additionalTableName);
							}
						}
					}
					proceed = false;
				}
			}
			if (!proceed) {
				jsonData = getTableFormDataReactiveCldBasic(tableNames, tables, svr);
			} else {
				DbDataObject tempDboField = null;
				if (reqObject != null) {
					boolean basicData = false;
					for (int i = 0; i < tables.size(); i++) {
						DbDataObject dbo = tables.get(i);
						String table_name = tableNames.get(i);
						Long tableType = findTableType(table_name);
						if (table_name.equals(VC.DISASTER)) {
							typetoGet = dbr.findFieldList(table_name, null, VC.EMPTY_STRING, svr);
						} else {
							typetoGet = svr.getObjectsByParentId(tableType, svCONST.OBJECT_TYPE_FIELD, null, 0, 0,
									VC.SORT_ORDER);
						}

						for (int n = 0; n < typetoGet.getItems().size(); n++) {
							tempDboField = typetoGet.getItems().get(n);
							String tmpField = tempDboField.getVal(VC.FIELD_NAME).toString();
							if (!basicData) {
								jsonData.addProperty(VC.OBJECT_ID, dbo.getObjectId());
								jsonData.addProperty(VC.OBJECT_TYPE, dbo.getObjectType());
								jsonData.addProperty(VC.PKID, dbo.getPkid());
								jsonData.addProperty(VC.PARENT_ID, dbo.getParentId());
								basicData = true;
							}
							if (processField(tmpField)) {
								jsonData = addValueToJsonObject1(jsonData, dbo, tempDboField);

								if (tempDboField.getVal(VC.REFERENTIAL_TABLE) != null
										&& tempDboField.getVal(VC.REFERENTIAL_FIELD) != null) {

									JsonObject guiMetadata = null;
									if (tempDboField.getVal(VC.GUI_METADATA) != null)
										guiMetadata = (new Gson()).fromJson(
												tempDboField.getVal(VC.GUI_METADATA).toString(), JsonObject.class);
									JsonObject jsonreactGUI = null;
									if (guiMetadata != null && guiMetadata.has(VC.REACT))
										jsonreactGUI = (JsonObject) guiMetadata.get(VC.REACT);

									if (jsonreactGUI != null && jsonreactGUI.has(VC.DENORMALIZED_MNEMONIC)) {

										DbDataObject denormalizedField = findField(
												tempDboField.getVal(VC.REFERENTIAL_TABLE).toString(),
												jsonreactGUI.get(VC.DENORMALIZED_MNEMONIC).getAsString(), svr);
										DbDataObject denormalizedData = getDbDataObjectFromDenormalizedField(
												tempDboField.getVal(VC.REFERENTIAL_TABLE).toString(),
												tempDboField.getVal(VC.REFERENTIAL_FIELD).toString(),
												dbo.getVal(tmpField), svr);
										if (denormalizedField != null && denormalizedData != null) {
											DbDataObject tempField = new DbDataObject();
											tempField.fromSimpleJson(denormalizedField.toSimpleJson());
											tempField.setVal(VC.FIELD_NAME, tmpField + "."
													+ denormalizedField.getVal(VC.FIELD_NAME).toString());
											jsonData = addValueToJsonObject1(jsonData, denormalizedData, tempField);
										}
									}
								}
							}
							Geometry geom = SvGeometry.getGeometry(dbo);
							JsonArray jArray = new JsonArray();
							if ("GEOM".equalsIgnoreCase(tmpField)) {
								String useRealGeom = svp.getParamString("param.useRealGeom");
								if (useRealGeom != null && "Y".equalsIgnoreCase(useRealGeom) && geom != null) {
									GeoJsonWriter geoj = new GeoJsonWriter();
									String stringedPoly = geoj.write(geom);
									JsonObject jsonedPoly = new JsonObject();
									Gson gs = new Gson();
									jsonedPoly = gs.fromJson(stringedPoly, JsonObject.class);
									jsonData.add(VC.MULTIPOLYGEOMETRY, jsonedPoly);
								} else {
									if (geom != null)
										for (int j = 0; j < geom.getNumGeometries(); j++) {
											Geometry gm = geom.getGeometryN(j);
											Polygon[] polyarray = new Polygon[gm.getNumGeometries()];
											JsonObject elementXY = new JsonObject();
											for (int k = 0; k < gm.getNumGeometries(); k++) {
												polyarray[k] = (Polygon) gm.getGeometryN(k);
												Polygon tmpPoly = polyarray[k];
												Coordinate[] arrayX = tmpPoly.getCoordinates();
												StringBuilder coordBuilderX = new StringBuilder();
												StringBuilder coordBuilderY = new StringBuilder();
												for (int m = 0; m < arrayX.length; m++) {
													Long xL = (Long) Math.round(arrayX[m].y);
													Long yL = (Long) Math.round(arrayX[m].x);
													coordBuilderX.append(xL.toString() + "\n");
													coordBuilderY.append(yL.toString() + "\n");
												}
												coordBuilderX.delete(coordBuilderX.length() - 1,
														coordBuilderX.length());
												coordBuilderY.delete(coordBuilderY.length() - 1,
														coordBuilderY.length());
												elementXY.addProperty("cordxvals", coordBuilderX.toString());
												elementXY.addProperty("cordyvals", coordBuilderY.toString());
											}
											jArray.add(elementXY);
										}
									jsonData.add(VC.MULTYPOLYARRAY, jArray);
								}
							}
						}
					}
				} else {
					if (objectid == 0 && formVals != null) {
						for (Entry<String, List<String>> entry : formVals.entrySet()) {
							if (entry.getKey() != null && !entry.getKey().isEmpty()
									&& !Objects.isNull(entry.getValue().get(0))) {
								String value = entry.getValue().get(0);
								if (!value.equals(VC.EMPTY_STRING)) {
									String key = entry.getKey();
									switch (tableName) {
									case VC.ASSET_TYPE:
										switch (key) {
										case VC.SUBSECTOR:
											jsonData.addProperty(VC.SUBSECTOR, value);
											break;
										default:
											break;
										}
										break;
									case VC.DISASTER:
										switch (key) {
										case VC.TYPE:
											jsonData.addProperty(VC.TYPE, value);
											break;
										case VC.TYPE_CODELIST:
											jsonData.addProperty(VC.TYPE_CODELIST, value);
											break;
										default:
											break;
										}
										break;
									default:
										break;
									}
								}
							}
						}
					}
				}
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_table_form_data),
					I18n.getText(VC.dala_success_get_table_form_data), jsonData);
		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
			return handleException(e, jrh, VC.dala_error_get_table_form_data);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/getCurrentCurrency/{sessionId}")
	@GET
	@Produces("text/html;charset=utf-8")
	public Response getCurrentCurrency(@PathParam("sessionId") String sessionId) {
		String currentCurrency = VC.EMPTY_STRING;
		ResponseHandler jrh = new ResponseHandler();
		try (SvReader svr = new SvReader(sessionId);) {
			DbDataArray currencies = svr.getObjectsByTypeId(SvReader.getTypeIdByName(VC.CURRENCY), null, null, null);
			if (!currencies.isEmpty()) {
				ArrayList<DbDataObject> items = currencies.getSortedItems(VC.PKID, true);
				currentCurrency = items.get(items.size() - 1).getVal(VC.CURRENCY_CODE).toString();
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_currency),
					I18n.getText(VC.dala_success_get_currency), currentCurrency);
		} catch (Exception e) {
			log4j.error("General error: ", e);
			return handleException(e, jrh, VC.dala_error_get_currency);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	@Path("/changeCurrency/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response changeCurrency(@PathParam("sessionId") String sessionId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_change_currency),
				I18n.getText(VC.dala_success_change_currency), new JsonObject());

		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr)) {
			Currency currency = new Currency();

			if (formVals != null) {
				for (Entry<String, List<String>> entry : formVals.entrySet()) {
					if (entry.getKey() != null && !entry.getKey().isEmpty()) {
						Currency.setValue(currency, entry.getKey(), entry.getValue().get(0));
					}
				}
			}
			currency.saveObject(currency, svw);

		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_change_currency);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * 
	 * Only for Currency (for now)
	 * 
	 */
	@Path("/getTableData/{session_id}/{table_name}/{no_rec}")
	@GET
	@Produces("application/json")
	public Response getTableData(@PathParam("session_id") String sessionId, @PathParam("table_name") String tableName,
			@PathParam("no_rec") Integer recordNumber, @Context HttpServletRequest httpRequest) {
		JsonArray jarr = new JsonArray();
		JsonObject job = new JsonObject();
		DbReader dbr = null;
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			Long tableID = findTableType(tableName);
			DbDataArray data = svr.getObjectsByTypeId(tableID, null, recordNumber, 0);
			if (tableName.equals(VC.CURRENCY)) {
				// DESC
				ArrayList<DbDataObject> items = null;
				items = data.getSortedItems(VC.PKID, true);
				Collections.reverse(items);
				data = new DbDataArray();
				for (DbDataObject dbo : items) {
					data.addDataItem(dbo);
				}
			}

			for (DbDataObject dbo : data.getItems()) {
				if (tableName.equals(VC.CURRENCY)) {
					job = dbr.createCurrencyJsonObject(dbo, svr);
				}
				jarr.add(job);
			}

		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
			return Response.status(401).entity(e.getFormattedMessage()).build();
		}
		return Response.status(200).entity(jarr.toString()).build();
	}

	@Path("/getTableWithMultipleFilterPerSubsector/{sessionId}/{assetClaimId}")
	@GET
	@Produces("application/json")
	public Response getTableWithMultipleFilterPerSubsector(@PathParam("sessionId") String sessionId,
			@PathParam("assetClaimId") Long assetClaimId, @Context HttpServletRequest httpRequest) {
		DbDataObject assetClaim = null;
		DbDataObject assetType = null;
		String subsector = VC.EMPTY_STRING;
		Response resp = null;
		try (SvReader svr = new SvReader(sessionId)) {
			assetClaim = svr.getObjectById(assetClaimId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			if (assetClaim != null) {
				assetType = svr.getObjectById(Long.parseLong(assetClaim.getVal(VC.ASSET_TYPE_ID).toString()),
						SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			}
			if (assetType.getVal(VC.SUBSECTOR) != null) {
				subsector = assetType.getVal(VC.SUBSECTOR).toString();
			}
			resp = getTableFieldList(sessionId, VC.ASSET_TYPE, subsector, httpRequest);
		} catch (Exception e) {
			log4j.error("General error: ", e);
		}
		return resp;
	}

	/**
	 * procedure to translate ID of the table into name of the table
	 * 
	 * @param tableID Id of the table that needs to be translated
	 * @param svr     connected SvReader
	 * 
	 * @return String of the table name, null if that table is not found
	 */
	public static String getTableNameById(Long tableID, SvReader svr) {
		String ret = "";
		try {
			DbDataObject vControlFormsObject = svr.getObjectById(tableID, svCONST.OBJECT_TYPE_TABLE, null);
			ret = vControlFormsObject.getVal(VC.TABLE_NAME).toString();
			ret = ret.toUpperCase();
		} catch (SvException e) {
			log4j.error("General error: ", e);
		}
		return ret;
	}

	/**
	 * WS that gets all the assets claims by disaster claim in JSON format
	 * 
	 * @param sessionId
	 * @param parentId
	 * @param objectName
	 * @param rowLimit
	 * @param sortByField
	 * @param httpRequest
	 * @return
	 */
	@Path("/getAssetClaimsByDisasterClaim/{sessionId}/{parentId}/{objectName}/{rowLimit}/{sortByField}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAssetClaimsByDisasterClaim(@PathParam("sessionId") String sessionId,
			@PathParam("parentId") Long parentId, @PathParam("objectName") String objectName,
			@PathParam("rowLimit") Integer rowLimit, @PathParam("sortByField") String sortByField,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbDataObject assetClaim = null;
		DbDataObject assetType = null;
		JsonObject jObj = null;
		JsonArray jArray = new JsonArray();
		Long pobjectType = 0L;
		DbReader dbr = null;
		HelperMethods help = null;
		try (SvReader svr = new SvReader(sessionId)) {
			dbr = new DbReader();
			help = new HelperMethods();
			String locale = getLocaleId(svr);
			pobjectType = findTableType(objectName);
			ArrayList<DbDataObject> items = svr
					.getObjectsByParentId(parentId, pobjectType, null, rowLimit, 0, sortByField)
					.getSortedItems(sortByField, true);
			if (items.size() > 0) {
				for (int i = items.size(); --i >= 0;) {
					jObj = new JsonObject();
					assetClaim = items.get(i);
					assetType = svr.getObjectById(Long.parseLong(assetClaim.getVal(VC.ASSET_TYPE_ID).toString()),
							SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
					String commodityOrAsset = dbr.getAssetTypeTranslatedName(assetType, locale, svr);
					String location = dbr.findLocationFullNameWithLocale(
							Long.parseLong(assetClaim.getVal(VC.LOCATION_OBJ_ID).toString()), locale, svr);
					jObj.addProperty("ASSET_CLAIM.PARENT_ID", assetClaim.getParentId());
					jObj.addProperty("ASSET_CLAIM.OBJECT_ID", assetClaim.getObjectId());
					jObj.addProperty("ASSET_CLAIM.OBJECT_TYPE", assetClaim.getObjectType());
					jObj.addProperty("ASSET_CLAIM.STATUS", assetClaim.getStatus());
					jObj.addProperty("ASSET_CLAIM.LOCATION", location);
					jObj.addProperty("ASSET_CLAIM.COMMODITY_OR_ASSET", commodityOrAsset);
					help.checkIfFieldExistsAndFillJsonWithValue(assetType, VC.ASSET_CLAIM, VC.SUBSECTOR, jObj, svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.ASSET_TYPE_ID, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.UNIT, jObj, svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.C_DAMAGED_UNITS, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.C_DESTROYED_UNITS, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.PROPERTY_NAME, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.CADASTRAL_PARCEL, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.DAMAGED_UNITS, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.DESTROYED_UNITS, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.CLD_OBJECT_ID, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.LOCATION_OBJ_ID, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.LONGITUDE, jObj, svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.LATITUDE, jObj, svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.CADASTRAL_DIVISION, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.CADASTRAL_MUNIC, jObj,
							svr);
					help.checkIfFieldExistsAndFillJsonWithValue(assetClaim, VC.ASSET_CLAIM, VC.UNITS_BEFORE, jObj, svr);
					jArray.add(jObj);
				}
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_getAssetClaimsByDisasterClaim),
					I18n.getText(VC.dala_success_getAssetClaimsByDisasterClaim), jArray);
		} catch (SvException e) {
			log4j.error("SvException in getAssetClaimsByDisasterClaim : ", e);
			return handleException(e, jrh, VC.dala_error_getAssetClaimsByDisasterClaim);
		} catch (Exception e) {
			log4j.error("Exception in getAssetClaimsByDisasterClaim: ", e);
			return handleException(e, jrh, VC.dala_error_getAssetClaimsByDisasterClaim);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that valuates indicators for a given disaster
	 * 
	 * @param sessionId
	 * @param disasterId
	 * @param httpRequest
	 * @return
	 * @throws SvException
	 */
	@Path("/valuateIndicators/{sessionId}/{disasterId}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response valuateIndicators(@PathParam("sessionId") String sessionId,
			@PathParam("disasterId") Long disasterId, @Context HttpServletRequest httpRequest) throws SvException {
		ResponseHandler jrh = new ResponseHandler();
		DbDataArray disasterClaims = new DbDataArray();
		DbDataArray assetClaims = new DbDataArray();
		DbDataArray finalDbArray = null;
		List<DbDataObject> indicatorList = null;
		DLIndicators indicators = new DLIndicators(sessionId);
		try {
			indicatorList = new ArrayList<>();
			DateTime dateTime = new DateTime();
			DbDataObject disaster = indicators.svr.getObjectById(disasterId, SvReader.getTypeIdByName(VC.DISASTER),
					null);
			if (disaster != null) {
				disasterClaims = indicators.svr.getObjectsByParentId(disaster.getObjectId(),
						SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
				if (disasterClaims == null || disasterClaims.isEmpty()) {
					jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_no_disaster_claims),
							I18n.getText(VC.dala_error_no_disaster_claims), new JsonObject());
					throw (new SvException(VC.dala_error_no_disaster_claims, indicators.svr.getInstanceUser()));
				}
				List<DbDataObject> annualCropsAssetClaims = new ArrayList<>();
				List<DbDataObject> perrenialCropsAssetClaims = new ArrayList<>();
				List<DbDataObject> livestockAssetClaims = new ArrayList<>();
				List<DbDataObject> aquacultureAssetClaims = new ArrayList<>();
				List<DbDataObject> fisheriesAssetClaims = new ArrayList<>();
				List<DbDataObject> forestryAssetClaims = new ArrayList<>();
				List<DbDataObject> itemsAssetClaims = new ArrayList<>();
				DbDataObject assetType = new DbDataObject();
				int numDisasterClaims = disasterClaims.size();

				// DIVIDE
				for (DbDataObject disasterClaim : disasterClaims.getItems()) {
					assetClaims = indicators.svr.getObjectsByParentId(disasterClaim.getObjectId(),
							SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
					for (DbDataObject assetClaim : assetClaims.getItems()) {
						assetType = indicators.svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
								SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
						String subsector = assetType.getVal(VC.SUBSECTOR).toString();
						switch (subsector) {
						case VC.codeValue_1:
							String category = assetType.getVal(VC.CATEGORY).toString();
							if (category.equals(VC.codeValue_11)) {
								annualCropsAssetClaims.add(assetClaim);
							} else if (category.equals(VC.codeValue_12)) {
								perrenialCropsAssetClaims.add(assetClaim);
							} else {
								annualCropsAssetClaims.add(assetClaim);
								perrenialCropsAssetClaims.add(assetClaim);
							}
							break;
						case VC.codeValue_2:
							livestockAssetClaims.add(assetClaim);
							break;
						case VC.codeValue_3:
							aquacultureAssetClaims.add(assetClaim);
							break;
						case VC.codeValue_4:
							fisheriesAssetClaims.add(assetClaim);
							break;
						case VC.codeValue_5:
							forestryAssetClaims.add(assetClaim);
							break;
						case VC.codeValue_6:
							itemsAssetClaims.add(assetClaim);
							break;
						default:
							throw (new SvException(VC.dala_error_invalid_subsector, indicators.svr.getInstanceUser()));
						}
					}
				}
				Long calcNumber = indicators.generateCalculationNumber(disasterId);
				// CONQUER
				if (annualCropsAssetClaims.size() > 0) {
					indicatorList.addAll(indicators.calculateIndicatorsForLivestockCropsAndAquaculture(
							annualCropsAssetClaims, numDisasterClaims, VC.ANNUAL, dateTime, calcNumber, disasterId));
				}
				if (perrenialCropsAssetClaims.size() > 0) {
					indicatorList.addAll(
							indicators.calculateIndicatorsForLivestockCropsAndAquaculture(perrenialCropsAssetClaims,
									numDisasterClaims, VC.PERRENIAL, dateTime, calcNumber, disasterId));
				}
				if (livestockAssetClaims.size() > 0) {
					indicatorList.addAll(indicators.calculateIndicatorsForLivestockCropsAndAquaculture(
							livestockAssetClaims, numDisasterClaims, VC.LIVESTOCK, dateTime, calcNumber, disasterId));
				}
				if (aquacultureAssetClaims.size() > 0) {
					indicatorList.addAll(
							indicators.calculateIndicatorsForLivestockCropsAndAquaculture(aquacultureAssetClaims,
									numDisasterClaims, VC.AQUACULTURE, dateTime, calcNumber, disasterId));
				}
				if (forestryAssetClaims.size() > 0) {
					indicatorList.addAll(indicators.calculateIndicatorsForForestry(forestryAssetClaims,
							numDisasterClaims, VC.FORESTRY, dateTime, calcNumber, disasterId));
				}
				if (itemsAssetClaims.size() > 0) {
					indicatorList.addAll(indicators.calculateIndicatorsForItems(itemsAssetClaims, numDisasterClaims,
							VC.ITEMS, dateTime, calcNumber, disasterId));
				}
				finalDbArray = new DbDataArray(indicatorList);
				indicators.svw.saveObject(finalDbArray);
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate),
						I18n.getText(VC.dala_success_valuate), new JsonObject());
			} else {
				throw (new SvException(VC.dala_error_no_disaster_found, indicators.svr.getInstanceUser()));
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_valuate_indicators);
		} finally {
			indicators.closeResources();
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that fetches all pairs of dates and calc numbers for a given disaster
	 * 
	 * @param sessionId
	 * @param disasterId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getExistingIndicatorValuations/{sessionId}/{disasterId}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getExistingIndicatorValuations(@PathParam("sessionId") String sessionId,
			@PathParam("disasterId") Long disasterId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = new JsonArray();
		HelperMethods help = new HelperMethods();
		DbDataArray pairsIndicator = null;
		TreeMap<String, Long> pairs = null;
		NavigableMap<String, Long> sorted = null;
		DLIndicators indicators = null;
		try {
			indicators = new DLIndicators(sessionId);
			pairs = new TreeMap<>();
			sorted = new TreeMap<>();
			pairsIndicator = indicators.getSvr().getObjectsByParentId(disasterId,
					SvReader.getTypeIdByName(VC.DL_INDICATORS), null);
			for (DbDataObject row : pairsIndicator.getItems()) {
				String date = row.getVal(VC.CALC_DATE).toString();
				Long calcNumber = Long.parseLong(row.getVal(VC.CALC_NUMBER).toString());
				pairs.put(date, calcNumber);
			}
			sorted = pairs.descendingMap();
			jArray = help.convertAllPairsToJson(sorted);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate),
					I18n.getText(VC.dala_success_valuate), jArray);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_existing_indicator_values);
		} finally {
			indicators.closeResources();
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that returns all the subsectors that have associated indicators
	 * 
	 * @param sessionId
	 * @param disasterId
	 * @param calcNumber
	 * @param httpRequest
	 * @return
	 */
	@Path("/getEligibleSubsectors/{sessionId}/{calcNumber}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getEligibleSubsectors(@PathParam("sessionId") String sessionId,
			@PathParam("calcNumber") Long calcNumber, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = new JsonArray();
		DLIndicators indicators = null;
		try {
			indicators = new DLIndicators(sessionId);
			Boolean annual = indicators.getIndicatorsPerSubsectorAndCalcNumber(calcNumber, VC.codeValue_1, VC.ANNUAL);
			Boolean perrenial = indicators.getIndicatorsPerSubsectorAndCalcNumber(calcNumber, VC.codeValue_1,
					VC.PERRENIAL);
			Boolean livestock = indicators.getIndicatorsPerSubsectorAndCalcNumber(calcNumber, VC.codeValue_2,
					VC.EMPTY_STRING);
			Boolean aquaculture = indicators.getIndicatorsPerSubsectorAndCalcNumber(calcNumber, VC.codeValue_3,
					VC.EMPTY_STRING);
			Boolean forestry = indicators.getIndicatorsPerSubsectorAndCalcNumber(calcNumber, VC.codeValue_5,
					VC.EMPTY_STRING);
			Boolean items = indicators.getIndicatorsPerSubsectorAndCalcNumber(calcNumber, VC.codeValue_6,
					VC.EMPTY_STRING);
			indicators.fillJsonArrayWithEligibleSubsectors(jArray, annual,
					indicators.dbr.getTranslatedSubsector("dala.annual", indicators.svr), "ANNUAL_CROPS");
			indicators.fillJsonArrayWithEligibleSubsectors(jArray, perrenial,
					indicators.dbr.getTranslatedSubsector("dala.perennial", indicators.svr), "PERRENIAL_CROPS");
			indicators.fillJsonArrayWithEligibleSubsectors(jArray, livestock,
					indicators.dbr.getTranslatedSubsector("dala.livestock", indicators.svr), VC.LIVESTOCK);
			indicators.fillJsonArrayWithEligibleSubsectors(jArray, aquaculture,
					indicators.dbr.getTranslatedSubsector("dala.aquaculture", indicators.svr), VC.AQUACULTURE);
			indicators.fillJsonArrayWithEligibleSubsectors(jArray, forestry,
					indicators.dbr.getTranslatedSubsector("dala.forestry", indicators.svr), VC.FORESTRY);
			indicators.fillJsonArrayWithEligibleSubsectors(jArray, items,
					indicators.dbr.getTranslatedSubsector("dala.items", indicators.svr), VC.ITEMS);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate),
					I18n.getText(VC.dala_success_valuate), jArray);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_existing_indicator_values);
		} finally {
			indicators.closeResources();
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that fetches indicators that has been selected from the view
	 * 
	 * @param sessionId
	 * @param disasterId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/getIndicatorsWithMultipleFilters/{sessionId}")
	@POST
	@Produces(MediaType.APPLICATION_JSON)
	public Response getIndicatorsWithMultipleFilters(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DLIndicators indicators = null;
		JsonArray jArray = null;
		DbDataArray fetchedIndicators = null;
		try {
			jArray = new JsonArray();
			indicators = new DLIndicators(sessionId);
			String localeId = getLocaleId(indicators.svr);
			fetchedIndicators = indicators.fetchIndicatorsWithMultipleFilters(formVals, indicators, jrh);
			if (fetchedIndicators != null && !fetchedIndicators.isEmpty()) {
				jArray = indicators.createJsonOfIndicators(fetchedIndicators, localeId);
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_valuate),
						I18n.getText(VC.dala_success_valuate), jArray);
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_no_subsector_selected),
						I18n.getText(VC.dala_error_no_subsector_selected), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_existing_indicator_values);
		} finally {
			indicators.closeResources();
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that returns fetched SVAROG_ORG_UNITS for the provided user with
	 * translated values
	 * 
	 * @param sessionId
	 * @param userNameObjId
	 * @param httpRequest
	 * @return
	 * @throws SvException
	 */
	@Path("/getAllOrgUnitsPerUser/{sessionId}/{userObjId}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAllOrgUnitsPerUser(@PathParam("sessionId") String sessionId,
			@PathParam("userObjId") Long userObjId, @Context HttpServletRequest httpRequest) throws SvException {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = null;
		DbDataArray linkedOrgUnits = null;
		DbDataObject linkType = null;
		DbReader dbr = null;
		HelperMethods help = null;
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			help = new HelperMethods();
			jArray = new JsonArray();
			linkType = SvReader.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER, svCONST.OBJECT_TYPE_ORG_UNITS);
			linkedOrgUnits = svr.getObjectsByLinkedId(userObjId, linkType, null, 0, 0);
			help.fillOrgUnitsJsonWithTranslatedValues(linkedOrgUnits, jArray, dbr, svr);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_all_org_units_per_user);
		}
		return Response.status(200).entity(jArray.toString()).build();
	}

	/**
	 * WS that fetches objects with multiple custom search filters and associateds
	 * org units per user
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/getDisasterClaimsWithMultipleFiltersOrgUnit/{sessionId}")
	@POST
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDisasterClaimsWithMultipleFiltersOrgUnit(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = null;
		DbDataArray initialData = null;
		List<String> linkedOrgUnitNames = null;
		DbReader dbr = null;
		DbDataObject disasterClaimLocation = null;
		Long locationObjId = 0L;
		String level = VC.EMPTY_STRING;
		String levelColumn = VC.EMPTY_STRING;
		DbDataArray result = null;
		String tableName = VC.EMPTY_STRING;
		HelperMethods help = null;
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId)) {
			locale = getLocaleId(svr);
			jArray = new JsonArray();
			help = new HelperMethods();
			dbr = new DbReader();
			result = new DbDataArray();
			tableName = formVals.get(VC.TABLE_NAME).get(0).toString();
			switch (tableName) {
			case VC.ENTITY:
				initialData = dbr.fetchEntitiesWithMultipleFilters(formVals, svr);
				break;
			case VC.DISASTER_CLAIM:
				initialData = dbr.fetchDisasterClaimsWithMultipleFilters(formVals, svr);
				break;
			case VC.DISASTER:
				initialData = dbr.fetchDisastersWithMultipleFilters(formVals, svr);
				break;
			}
			linkedOrgUnitNames = dbr.getAllOrgUnitNamesPerUser(svr);
			if (!linkedOrgUnitNames.contains(VC.HEADQUARTER)) {
				for (DbDataObject fetched : initialData.getItems()) {
					locationObjId = Long.parseLong(fetched.getVal(VC.LOCATION_OBJ_ID).toString());
					disasterClaimLocation = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION),
							null);
					level = disasterClaimLocation.getVal(VC.LEVEL).toString();
					levelColumn = disasterClaimLocation.getVal(VC.LEVEL + "_" + level).toString();
					for (String unitName : linkedOrgUnitNames) {
						if (levelColumn.startsWith(unitName)) {
							result.addDataItem(fetched);
							break;
						}
					}
				}
			}
			if (result.isEmpty()) {
				result = initialData;
			}
			switch (tableName) {
			case VC.ENTITY:
				help.fillEntityJsonWithGenericValues(result, jArray, locale, dbr, svr);
				break;
			case VC.DISASTER_CLAIM:
				help.fillDisasterClaimJsonWithGenericValues(result, jArray, dbr, getLocaleId(svr), svr);
				break;
			case VC.DISASTER:
				help.fillDisasterJsonWithGenericValues(result, jArray, dbr, locale, svr);
				break;
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_disaster_claims_multiple_filters_org_units);
		}
		return Response.status(200).entity(jArray.toString()).build();
	}

	/**
	 * WS that fetches data for DISASTER and DISASTER_CLAIM filtered by the logged
	 * in user's attached SVAROG_ORG_UNITS
	 * 
	 * @param sessionId
	 * @param tableName
	 * @param entityType
	 * @param httpRequest
	 * @return
	 */
	@Path("/getDataFilteredByOrgUnits/{sessionId}/{tableName}/{entityType}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDataFilteredByOrgUnits(@PathParam("sessionId") String sessionId,
			@PathParam("tableName") String tableName, @PathParam("entityType") String entityType,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonArray jArray = new JsonArray();
		DbReader dbr = null;
		DbDataArray result = new DbDataArray();
		DbDataArray claims = new DbDataArray();
		List<DbDataObject> entities = new ArrayList<>();
		List<DbDataObject> array = null;
		HelperMethods help = null;
		String locale = VC.EMPTY_STRING;
		Long objectId = 0L;
		DbDataObject location = null;
		try (SvReader svr = new SvReader(sessionId)) {
			locale = getLocaleId(svr);
			help = new HelperMethods();
			dbr = new DbReader();
			if (!tableName.matches(VC.LOCATION + VC.PIPE_REGEX + VC.FILTER_LOCATIONS)) {
				array = svr.getObjectsByTypeId(SvReader.getTypeIdByName(tableName), null, null, null)
						.getSortedItems(VC.PKID, true);
				if (tableName.equals(VC.ENTITY)) {
					for (DbDataObject entity : array) {
						if (entity.getAsString(VC.ENTITY_TYPE).equals(entityType)) {
							entities.add(entity);
						}
					}
					array = entities;
				}
				Collections.reverse(array);
				claims = new DbDataArray(array);
				result = dbr.filterDataByOrgUnits(svr, claims);
			}
			switch (tableName) {
			case VC.DISASTER_CLAIM:
				help.fillDisasterClaimJsonWithGenericValues(result, jArray, dbr, locale, svr);
				break;
			case VC.ENTITY:
				help.fillEntityJsonWithGenericValues(result, jArray, locale, dbr, svr);
				break;
			case VC.DISASTER:
				help.fillDisasterJsonWithGenericValues(result, jArray, dbr, locale, svr);
				break;
			case VC.LOCATION:
				objectId = Long.parseLong(entityType);
				location = svr.getObjectById(objectId, SvReader.getTypeIdByName(VC.LOCATION), null);
				help.fillLocationJsonWithGenericValues(location, jArray, dbr, locale, svr);
				break;
			case VC.FILTER_LOCATIONS:
				help.fillFilteredLocationsJson(entityType.length() / 2, entityType, jArray, dbr, locale, svr);
				break;
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_all_disaster_claims),
					I18n.getText(VC.dala_success_get_all_disaster_claims), jArray);
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_all_disaster_claims);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that returns all available disasters
	 * 
	 * @param sessionId
	 * @param locationObjId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getAvailableDisasters/{sessionId}/{locationObjId}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAvailableDisasters(@PathParam("sessionId") String sessionId,
			@PathParam("locationObjId") Long locationObjId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		Validations val = new Validations();
		JsonArray jArray = new JsonArray();
		DbReader dbr = new DbReader();
		HelperMethods help = null;
		String locale = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId)) {
			help = new HelperMethods();
			locale = getLocaleId(svr);
			DbDataArray activeDisasters = dbr.getValidDisasters(svr);
			DbDataArray result = new DbDataArray();
			if (locationObjId != 0L) {
				DbDataObject currentDisasterClaim = new DbDataObject();
				currentDisasterClaim.setVal(VC.LOCATION_OBJ_ID, locationObjId);
				for (DbDataObject disaster : activeDisasters.getItems()) {
					currentDisasterClaim.setVal(VC.DISASTER_ID, disaster.getObjectId());
					if (val.checkIfClaimLocationIsSubordineOfDisasterLocation(currentDisasterClaim, svr)) {
						result.addDataItem(disaster);
					}
				}
			} else {
				result = activeDisasters;
			}
			result = dbr.filterDataByOrgUnits(svr, result);
			help.fillDisasterJsonWithGenericValues(result, jArray, dbr, locale, svr);
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_available_disasters),
					I18n.getText(VC.dala_success_get_available_disasters), jArray);
		} catch (Exception e) {
			jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_get_available_disasters),
					I18n.getText(VC.dala_error_get_available_disasters), new JsonObject());
			return handleException(e, jrh, VC.dala_error_get_available_disasters);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that attaches specified SVAROG_USER to SVAROG_ORG_UNIT
	 * 
	 * @param sessionId
	 * @param orgUnitId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/attachUserToOrgUnit/{sessionId}/{orgUnitId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("text/html;charset=utf-8")
	public Response attachUserToOrgUnit(@PathParam("sessionId") String sessionId,
			@PathParam("orgUnitId") String orgUnitId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		String resultMsgLbl = VC.dala_error_user_to_org_unit_attached;
		ResponseHandler jrh = new ResponseHandler();
		JsonObject jsonData = null;
		Gson gson = new Gson();
		UserManager um = new UserManager();
		try {
			for (Entry<String, List<String>> entry : formVals.entrySet()) {
				if (entry.getKey() != null && !entry.getKey().isEmpty()) {
					String key = entry.getKey();
					jsonData = gson.fromJson(key, JsonObject.class);
				}
			}
			if (jsonData != null && jsonData.has(VC.OBJ_ARRAY)) {
				resultMsgLbl = um.attachUserToOrgUnit(orgUnitId, jsonData.get(VC.OBJ_ARRAY).getAsJsonArray(),
						sessionId);
			}
			if (resultMsgLbl.startsWith("dala_success")) {
				jrh.create(MessageType.SUCCESS, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl),
						new JsonObject());
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl), new JsonObject());
			}
		} catch (SvException e) {
			log4j.error("Error in attachUserToOrgUnit: " + ((SvException) e).getFormattedMessage(), e);
			jrh.create(MessageType.ERROR, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl), new JsonObject());
		} catch (Exception e) {
			log4j.error("General error in attachUserToOrgUnit", e);
			jrh.create(MessageType.ERROR, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl), new JsonObject());
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that detaches specified SVAROG_USER from SVAROG_ORG_UNIT
	 * 
	 * @param sessionId
	 * @param orgUnitId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 * @throws Exception
	 */
	@Path("/detachUserToOrgUnit/{sessionId}/{groupName}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("text/html;charset=utf-8")
	public Response detachUserToOrgUnit(@PathParam("sessionId") String sessionId,
			@PathParam("groupName") String orgUnitId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) throws Exception {
		JsonObject jsonData = null;
		Gson gson = new Gson();
		UserManager um = new UserManager();
		ResponseHandler jrh = new ResponseHandler();
		try {
			for (Entry<String, List<String>> entry : formVals.entrySet()) {
				if (entry.getKey() != null && !entry.getKey().isEmpty()) {
					String key = entry.getKey();
					jsonData = gson.fromJson(key, JsonObject.class);
				}
			}
			if (jsonData != null && jsonData.has(VC.OBJ_ARRAY)) {
				jrh = um.detachUserFromOrgUnit(orgUnitId, jsonData.get(VC.OBJ_ARRAY).getAsJsonArray(), sessionId);
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_adm_console_bad_json),
						I18n.getText(VC.dala_error_adm_console_bad_json), new JsonObject());
			}
		} catch (SvException e) {
			log4j.error("Error in detachUserToOrgUnit: " + ((SvException) e).getFormattedMessage(), e);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Ws that creates static json schema for registering and editing users
	 * 
	 * @param sessionId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getRegisterUserJsonSchema/{sessionId}/{type}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getRegisterUserJsonSchema(@PathParam("sessionId") String sessionId, @PathParam("type") String type,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		String jsonSchema = VC.EMPTY_STRING;
		ReactJsonBuilder builder = null;
		try (SvReader svr = new SvReader(sessionId)) {
			builder = new ReactJsonBuilder();
			switch (type) {
			case "register":
				jsonSchema = builder.getRegisterUserJsonSchema();
				break;
			case "edit":
				jsonSchema = builder.getEditUserJsonSchema();
				break;
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_user_json_schema);
		}
		return Response.status(200).entity(jsonSchema.toString()).build();
	}

	/**
	 * Ws that creates UI schema for registering users
	 * 
	 * @param sessionId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getRegisterUserUiSchema/{sessionId}/")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getRegisterUserUiSchema(@PathParam("sessionId") String sessionId,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		String jsonSchema = VC.EMPTY_STRING;
		ReactJsonBuilder builder = null;
		try (SvReader svr = new SvReader(sessionId)) {
			builder = new ReactJsonBuilder();
			jsonSchema = builder.getRegisterUserUiSchema();
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_user_ui_schema);
		}
		return Response.status(200).entity(jsonSchema.toString()).build();
	}

	/**
	 * Fetch all location levels by a location
	 * 
	 * @param sessionId
	 * @param locationObjId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getLocationLevels/{sessionId}/{locationObjId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getLocationLevels(@PathParam("sessionId") String sessionId,
			@PathParam("locationObjId") Long locationObjId, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonObject jObj = new JsonObject();
		jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_get_location_levels),
				I18n.getText(VC.dala_error_get_location_levels), jObj);
		try (SvReader svr = new SvReader(sessionId)) {
			DbDataObject location = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION), null);
			if (location != null && location.getVal(VC.LEVEL) != null) {
				String level = location.getVal(VC.LEVEL).toString();
				for (int i = 1; i <= Integer.parseInt(level); ++i) {
					jObj.addProperty(VC.LEVEL + "_" + i, location.getVal(VC.LEVEL + "_" + i).toString());
				}
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_location_levels),
						I18n.getText(VC.dala_success_get_location_levels), jObj);
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_location_levels);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * WS that creates user from admin console
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/createUserFromAdmConsole/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("text/html;charset=utf-8")
	public Response createUserFromAdmConsole(@PathParam("sessionId") String sessionId,
			MultivaluedMap<String, String> formVals, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		String resultMsgLbl = VC.dala_error_admConsole_bad_json_format;
		DbWriter dbw = new DbWriter();
		try {
			resultMsgLbl = dbw.createUser(formVals, sessionId);
			if (resultMsgLbl.equals(VC.dala_success_create_user)) {
				jrh.create(MessageType.SUCCESS, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl),
						new JsonObject());
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl), new JsonObject());
			}
		} catch (Exception e) {
			if (e instanceof SvException) {
				resultMsgLbl = ((SvException) e).getLabelCode();
				log4j.error("Error in creating user: " + ((SvException) e).getFormattedMessage(), e);
			}
			jrh.create(MessageType.ERROR, I18n.getText(resultMsgLbl), I18n.getText(resultMsgLbl), new JsonObject());
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Edit existing user
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/editUser/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("text/html;charset=utf-8")
	public Response editUser(@PathParam("sessionId") String sessionId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		DbWriter dbw = new DbWriter();
		String result = VC.EMPTY_STRING;
		List<String> protectedUsers = null;
		Long objectId = 0L;
		DbDataObject dboUser = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			dbr = new DbReader();
			dbw = new DbWriter();
			protectedUsers = DatabaseCustomCongifuration.protectedUsers;
			objectId = Long.parseLong(formVals.get(VC.OBJECT_ID).get(0));
			dboUser = svr.getObjectById(objectId, svCONST.OBJECT_TYPE_USER, null);
			if (dboUser != null) {
				if (protectedUsers.contains(dboUser.getVal(VC.USER_NAME).toString())) {
					jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_edit_protected_user),
							I18n.getText(VC.dala_error_edit_protected_user), new JsonObject());
					throw (new SvException(VC.dala_error_edit_protected_user, svr.getInstanceUser()));
				}
				result = dbw.editUser(formVals, dbr, svr, svw);
				jrh.create(MessageType.SUCCESS, I18n.getText(result), I18n.getText(result), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_edit_user);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Delete specified user
	 * 
	 * @param sessionId
	 * @param objectId
	 * @param httpRequest
	 * @return
	 */
	@Path("/deleteUser/{sessionId}/{objectId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("text/html;charset=utf-8")
	public Response deleteUser(@PathParam("sessionId") String sessionId, @PathParam("objectId") Long objectId,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbDataObject dboUser = null;
		List<String> protectedUsers = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr);) {
			protectedUsers = DatabaseCustomCongifuration.protectedUsers;
			dboUser = svr.getObjectById(objectId, svCONST.OBJECT_TYPE_USER, null);
			if (dboUser != null) {
				if (protectedUsers.contains(dboUser.getVal(VC.USER_NAME).toString())) {
					jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_protected_user),
							I18n.getText(VC.dala_error_protected_user), new JsonObject());
					throw (new SvException(VC.dala_error_protected_user, svr.getInstanceUser()));
				}
				svw.deleteObject(dboUser);
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_delete_user),
						I18n.getText(VC.dala_success_delete_user), new JsonObject());
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_delete_user);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Translate all locations preceding the given codeItemValue
	 * 
	 * @param sessionId
	 * @param codeItemValue
	 * @param httpRequest
	 * @return
	 */
	@Path("/getTranslatedLocations/{sessionId}/{codeItemValue}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTranslatedLocations(@PathParam("sessionId") String sessionId,
			@PathParam("codeItemValue") String codeItemValue, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		JsonObject jObj = new JsonObject();
		DbReader dbr = null;
		Integer levelColumn = 0;
		DbDataObject location = new DbDataObject();
		DbDataArray dataEntry = new DbDataArray();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = null;
		DbSearchCriterion dbCrit2 = null;
		Long locationObjId = 0L;
		String locale = VC.EMPTY_STRING;
		String fullLocation = VC.EMPTY_STRING;
		String lastLocation = VC.EMPTY_STRING;
		jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_get_translated_lcoations),
				I18n.getText(VC.dala_error_get_translated_lcoations), jObj);
		try (SvReader svr = new SvReader(sessionId)) {
			dbr = new DbReader();
			if (!codeItemValue.equals(VC.EMPTY_STRING)) {
				levelColumn = codeItemValue.length() / 2;
				dbCrit1 = new DbSearchCriterion(VC.LEVEL, DbSearchCriterion.DbCompareOperand.EQUAL,
						levelColumn.toString());
				dbCrit2 = new DbSearchCriterion(VC.LEVEL + "_" + levelColumn.toString(),
						DbSearchCriterion.DbCompareOperand.EQUAL, codeItemValue);
				dbse.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2);
				dataEntry = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
				if (!dataEntry.isEmpty()) {
					location = dataEntry.get(0);
				}
				if (location != null && location.getVal(VC.LEVEL) != null) {
					locationObjId = location.getObjectId();
					locale = getLocaleId(svr);
					fullLocation = dbr.findLocationFullNameWithLocale(locationObjId, locale, svr);
					jObj.addProperty("FULL_LOCATION", fullLocation);
					jObj.addProperty("LAST_LOCATION_OBJECT_ID", locationObjId);
					String[] locationsArr = fullLocation.split(VC.COMMA);
					lastLocation = locationsArr[locationsArr.length - 1].trim();
					jObj.addProperty("LAST_LOCATION", lastLocation);
					jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_translated_locations),
							I18n.getText(VC.dala_success_get_translated_locations), jObj);
				}
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_translated_lcoations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Subordinate locations for ASSET_CLAIM dependent dropdown
	 * 
	 * @param sessionId
	 * @param codeItemValue
	 * @param locationObjectId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getDependentDropDownAssetCLaim/{sessionId}/{codeItemValue}/{locationObjectId}")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDependentDropDownAssetCLaim(@PathParam("sessionId") String sessionId,
			@PathParam("codeItemValue") String codeItemValue, @PathParam("locationObjectId") Long locationObjectId,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbDataObject location = null;
		int level = 0;
		String columnToSearch = VC.EMPTY_STRING;
		DbDataArray dependentLocations = null;
		String result = VC.EMPTY_STRING;
		DbReader dbr = null;
		Response resp = null;
		JsonObject jObject = null;
		String location_obj_id = VC.EMPTY_STRING;
		DbDataArray filteredLocations = new DbDataArray();
		String codeValue = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId)) {
			jObject = new JsonObject();
			dbr = new DbReader();
			dependentLocations = new DbDataArray();
			location = svr.getObjectById(locationObjectId, SvReader.getTypeIdByName(VC.LOCATION), null);
			if (location != null) {
				level = (codeItemValue.length() / 2) + 1;
				columnToSearch = VC.LEVEL + "_" + String.valueOf(level);
				if (location.getVal(columnToSearch) != null) {
					dependentLocations = dbr.getDependentArea(codeItemValue, svr);
					filteredLocations = new DbDataArray();
					codeValue = location.getVal(columnToSearch).toString();
					for (DbDataObject depLoc : dependentLocations.getItems()) {
						if (depLoc.getVal(VC.CODE_VALUE).toString().equals(codeValue)) {
							filteredLocations.addDataItem(depLoc);
							break;
						}
					}
					location_obj_id = dbr.findLocationObjectId(codeItemValue, svr).toString();
					if (filteredLocations != null) {
						result = filteredLocations.toSimpleJson().toString();
						jObject = JsonParser.parseString(result).getAsJsonObject();
					}
					jObject.addProperty(VC.LOCATION_OBJ_ID, location_obj_id);
					jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_dep_drop_asset_claim),
							I18n.getText(VC.dala_success_get_dep_drop_asset_claim), jObject);
				} else {
					resp = getDependentDropdownOrgUnits(sessionId, codeItemValue);
				}
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_dep_drop_asset_claim);
		}
		if (resp != null) {
			return resp;
		} else {
			return Response.status(200).entity(jrh.getAll().toString()).build();
		}
	}

	/**
	 * WS that creates static JSON schema for location screen
	 * 
	 * @param sessionId
	 * @param httpRequest
	 * @return
	 */
	@Path("/getCustomLocationJsonSchema/{sessionId}/{screenType}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getCustomLocationJsonSchema(@PathParam("sessionId") String sessionId,
			@PathParam("screenType") String screenType, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		String jsonSchema = VC.EMPTY_STRING;
		String locale = VC.EMPTY_STRING;
		ReactJsonBuilder builder = null;
		try (SvReader svr = new SvReader(sessionId)) {
			builder = new ReactJsonBuilder();
			locale = getLocaleId(svr);
			switch (screenType) {
			case "orgUnit":
				jsonSchema = builder.getCustomLocationOrgUnitJsonSchema();
				break;
			case "location":
				jsonSchema = builder.getCustomLocationJsonSchema(locale);
				break;
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_location_json_schema);
		}
		return Response.status(200).entity(jsonSchema.toString()).build();
	}

	/**
	 * Get custom location UI schema
	 * 
	 * @param sessionId
	 * @param tableName
	 * @param httpRequest
	 * @return
	 */
	@Path("/getCustomUiSchema/{sessionId}/{tableName}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getCustomUiSchema(@PathParam("sessionId") String sessionId,
			@PathParam("tableName") String tableName, @Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		String uiSchema = VC.EMPTY_STRING;
		ReactJsonBuilder builder = null;
		try (SvReader svr = new SvReader(sessionId)) {
			builder = new ReactJsonBuilder();
			switch (tableName) {
			case VC.location:
				uiSchema = builder.getCustomLocationUiSchema();
				break;
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_user_ui_schema);
		}
		return Response.status(200).entity(uiSchema.toString()).build();
	}

	/**
	 * Get table form data with custom keys
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/getCustomFormData/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getCustomFormData(@PathParam("sessionId") String sessionId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		String locale = VC.EMPTY_STRING;
		String tableName = VC.EMPTY_STRING;
		JsonObject jObj = new JsonObject();
		Long objId = 0L;
		try (SvReader svr = new SvReader(sessionId)) {
			dbr = new DbReader();
			locale = getLocaleId(svr);
			if (formVals.get(VC.TABLE_NAME) != null) {
				tableName = formVals.get(VC.TABLE_NAME).get(0);
				switch (tableName) {
				case VC.LOCATION:
					objId = Long.parseLong(formVals.get(VC.OBJ_ID).get(0));
					jObj = dbr.getCustomLocationFormData(objId, jObj, locale, svr);
					jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_table_form_data),
							I18n.getText(VC.dala_success_get_table_form_data), jObj);
					break;
				}
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_table_form_data);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Detach SVAROG_USER from SVAROG_USER_GROUP
	 * 
	 * @param sessionId
	 * @param userObjId
	 * @param userGroupObjId
	 * @param httpRequest
	 * @return
	 */
	@Path("/detachUserFromGroup/{sessionId}/{userObjId}/{userGroupObjId}")
	@GET
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response detachUserFromGroup(@PathParam("sessionId") String sessionId,
			@PathParam("userObjId") Long userObjId, @PathParam("userGroupObjId") Long userGroupObjId,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbDataObject user = null;
		DbDataObject userGroup = null;
		List<String> protectedUsers = null;
		try (SvReader svr = new SvReader(sessionId); SvSecurity svs = new SvSecurity(svr)) {
			user = svr.getObjectById(userObjId, svCONST.OBJECT_TYPE_USER, null);
			userGroup = svr.getObjectById(userGroupObjId, svCONST.OBJECT_TYPE_GROUP, null);
			protectedUsers = DatabaseCustomCongifuration.protectedUsers;
			if (user != null && userGroup != null) {
				if (protectedUsers.contains(user.getAsString(VC.USER_NAME))) {
					jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_detach_protected_user),
							I18n.getText(VC.dala_error_detach_protected_user), new JsonObject());
					throw (new SvException(VC.dala_error_detach_protected_user, svr.getInstanceUser()));
				}
				svs.removeUserFromGroup(user, userGroup);
				jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_error_detach_user_group),
						I18n.getText(VC.dala_error_detach_user_group), new JsonObject());
			} else {
				jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_detach_user_group),
						I18n.getText(VC.dala_error_detach_user_group), new JsonObject());
				throw (new SvException(VC.dala_error_detach_user_group, svr.getInstanceUser()));
			}
		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_detach_user_group);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}

	/**
	 * Get valuations for disaster claim by multiple combined filters
	 * 
	 * @param sessionId
	 * @param formVals
	 * @param httpRequest
	 * @return
	 */
	@Path("/getAllValuations/{sessionId}")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces("application/json")
	public Response getAllValuations(@PathParam("sessionId") String sessionId, MultivaluedMap<String, String> formVals,
			@Context HttpServletRequest httpRequest) {
		ResponseHandler jrh = new ResponseHandler();
		DbReader dbr = null;
		JsonArray jArr = new JsonArray();
		String locale = VC.EMPTY_STRING;
		List<DbDataObject> disasterClaimsFromDisaster = null;
		List<DbDataObject> disasterClaimsFromEntity = null;
		DbDataArray finalDisasterClaims = null;
		Boolean hasDisaster = false;
		Boolean hasEntity = false;
		String subsector = VC.EMPTY_STRING;
		try (SvReader svr = new SvReader(sessionId);) {
			dbr = new DbReader();
			locale = getLocaleId(svr);
			if (formVals != null) {
				if (formVals.containsKey(VC.DISASTER_ID) || formVals.containsKey(VC.YEAR)) {
					hasDisaster = true;
					disasterClaimsFromDisaster = dbr.combineFiltersDisaster(formVals, svr);
				}
				if (formVals.containsKey(VC.ENTITY_ID) || formVals.containsKey(VC.DISASTER_CLAIM_ID)) {
					hasEntity = true;
					disasterClaimsFromEntity = dbr.combineFiltersEntity(formVals, svr);
				}
				if (formVals.containsKey(VC.SUBSECTOR)) {
					subsector = formVals.get(VC.SUBSECTOR).get(0);
				}
				if (hasDisaster && hasEntity) {
					Set<Long> entityIds = disasterClaimsFromEntity.stream().map(DbDataObject::getObjectId)
							.collect(Collectors.toSet());
					List<DbDataObject> intersection = disasterClaimsFromDisaster.stream()
							.filter(disasterClaim -> entityIds.contains(disasterClaim.getObjectId()))
							.collect(Collectors.toList());
					finalDisasterClaims = new DbDataArray(intersection);
				} else if (hasDisaster) {
					finalDisasterClaims = new DbDataArray(disasterClaimsFromDisaster);
				} else if (hasEntity) {
					finalDisasterClaims = new DbDataArray(disasterClaimsFromEntity);
				} else {
					finalDisasterClaims = svr.getObjectsByTypeId(SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null,
							null, null);
				}
				jArr = dbr.generateCalculationObject(finalDisasterClaims, subsector, locale, svr);
			} else {
				jArr = dbr.generateCalculationObject(
						svr.getObjectsByTypeId(SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null, null, null),
						subsector, locale, svr);
			}
			jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_get_calculations),
					I18n.getText(VC.dala_success_get_calculations), jArr);

		} catch (Exception e) {
			return handleException(e, jrh, VC.dala_error_get_calculations);
		}
		return Response.status(200).entity(jrh.getAll().toString()).build();
	}
}