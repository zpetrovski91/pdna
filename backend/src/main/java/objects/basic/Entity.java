package objects.basic;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.svarog.I18n;
import com.prtech.svarog.SvCore;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;

public class Entity {

	static final Logger log4j = LogManager.getLogger(Entity.class.getName());
	public String entity_name;
	public String surname;
	public String entity_type; // nvarchar(1) physical/legal
	public String identity_code;
	public String location;
	public long location_obj_id;
	public String address;
	public String state_registration_id;
	public String bpg;
	public String phone;
	public String mobile;
	public String additional_name;
	public String gender;
	public Date birth_date;
	public String note;

	public Entity() {
	}

	public Entity(String type, String identity_code, String name, String surname, String additional_name, String gender,
			String birth_date, String location, Long location_obj_id, String address, String bpg,
			String state_registration_id, String phone, String mobile, String note) throws SvException {
		this.entity_name = name;
		this.surname = surname;
		this.entity_type = type;
		this.identity_code = identity_code;
		this.location = location;
		this.location_obj_id = location_obj_id;
		this.address = address;
		this.state_registration_id = state_registration_id;
		this.bpg = bpg;
		this.phone = phone;
		this.mobile = mobile;
		this.additional_name = additional_name;
		this.gender = gender;
		this.birth_date = Date.valueOf(birth_date);
		this.note = note;
	}

	/**
	 * This method sets the values of various fields
	 * 
	 * @param obj
	 * @param entity
	 * @return
	 * @throws SvException
	 */
	static DbDataObject setValues(DbDataObject obj, DbDataObject entity) throws SvException {
		obj.setVal(VC.ENTITY_NAME, entity.getVal(VC.ENTITY_NAME));
		obj.setVal(VC.SURNAME, entity.getVal(VC.SURNAME));
		obj.setVal(VC.ENTITY_TYPE, entity.getVal(VC.ENTITY_TYPE));
		obj.setVal(VC.IDENTITY_CODE, entity.getVal(VC.IDENTITY_CODE));
		obj.setVal(VC.LOCATION, entity.getVal(VC.LOCATION));
		obj.setVal(VC.LOCATION_OBJ_ID, entity.getVal(VC.LOCATION_OBJ_ID));
		obj.setVal(VC.ADDRESS, entity.getVal(VC.ADDRESS));
		obj.setVal(VC.STATE_REGISTRATION_ID, entity.getVal(VC.STATE_REGISTRATION_ID));
		obj.setVal(VC.BPG, entity.getVal(VC.BPG));
		obj.setVal(VC.PHONE, entity.getVal(VC.PHONE));
		obj.setVal(VC.MOBILE, entity.getVal(VC.MOBILE));
		obj.setVal(VC.ADDITIONAL_NAME, entity.getVal(VC.ADDITIONAL_NAME));
		obj.setVal(VC.GENDER, entity.getVal(VC.GENDER));
		obj.setVal(VC.BIRTH_DATE, entity.getVal(VC.BIRTH_DATE));
		obj.setVal(VC.NOTE, entity.getVal(VC.NOTE));
		return obj;
	}

	/**
	 * Method that sets values to the internal Entity instance
	 * 
	 * @param e
	 * @param field
	 * @param value
	 * @return
	 */
	public static Entity setValue(Entity e, String field, Object value) {
		switch (field) {
		case VC.ENTITY_NAME:
			e.entity_name = value.toString();
			break;
		case VC.SURNAME:
			e.surname = value.toString();
			break;
		case VC.ENTITY_TYPE:
			e.entity_type = value.toString();
			break;
		case VC.IDENTITY_CODE:
			e.identity_code = value.toString();
			break;
		case VC.LOCATION:
			e.location = value.toString();
			break;
		case VC.LOCATION_OBJ_ID:
			e.location_obj_id = Long.parseLong(value.toString());
			break;
		case VC.ADDRESS:
			e.address = value.toString();
			break;
		case VC.STATE_REGISTRATION_ID:
			e.state_registration_id = value.toString();
			break;
		case VC.BPG:
			e.bpg = value.toString();
			break;
		case VC.PHONE:
			e.phone = value.toString();
			break;
		case VC.MOBILE:
			e.mobile = value.toString();
			break;
		case VC.ADDITIONAL_NAME:
			e.additional_name = value.toString();
			break;
		case VC.GENDER:
			e.gender = value.toString();
			break;
		case VC.BIRTH_DATE:
			e.birth_date = Date.valueOf(value.toString());
			break;
		case VC.NOTE:
			e.note = value.toString();
			break;
		default:
			break;
		}
		return e;
	}

	/**
	 * Method that gets values from the internal Entity instance
	 * 
	 * @param e
	 * @param field
	 * @return
	 */
	static Object getValue(Entity e, String field) {
		Object value = null;
		switch (field) {
		case VC.ENTITY_NAME:
			value = e.entity_name;
			break;
		case VC.SURNAME:
			value = e.surname;
			break;
		case VC.ENTITY_TYPE:
			value = e.entity_type;
			break;
		case VC.IDENTITY_CODE:
			value = e.identity_code;
			break;
		case VC.LOCATION:
			value = e.location;
			break;
		case VC.LOCATION_OBJ_ID:
			value = e.location_obj_id;
			break;
		case VC.ADDRESS:
			value = e.address;
			break;
		case VC.STATE_REGISTRATION_ID:
			value = e.state_registration_id;
			break;
		case VC.BPG:
			value = e.bpg;
			break;
		case VC.PHONE:
			value = e.phone;
			break;
		case VC.MOBILE:
			value = e.mobile;
			break;
		case VC.ADDITIONAL_NAME:
			value = e.additional_name;
			break;
		case VC.GENDER:
			value = e.gender;
			break;
		case VC.BIRTH_DATE:
			value = e.birth_date;
			break;
		case VC.NOTE:
			value = e.note;
			break;
		default:
			break;
		}
		return value;
	}

	static DbDataObject setValues(DbDataObject obj, Entity entity) throws SvException {
		obj.setVal(VC.ENTITY_NAME, entity.entity_name);
		obj.setVal(VC.SURNAME, entity.surname);
		obj.setVal(VC.ENTITY_TYPE, entity.entity_type);
		obj.setVal(VC.IDENTITY_CODE, entity.identity_code);
		obj.setVal(VC.LOCATION, entity.location);
		obj.setVal(VC.LOCATION_OBJ_ID, entity.location_obj_id);
		obj.setVal(VC.ADDRESS, entity.address);
		obj.setVal(VC.STATE_REGISTRATION_ID, entity.state_registration_id);
		obj.setVal(VC.BPG, entity.bpg);
		obj.setVal(VC.PHONE, entity.phone);
		obj.setVal(VC.MOBILE, entity.mobile);
		obj.setVal(VC.ADDITIONAL_NAME, entity.additional_name);
		obj.setVal(VC.GENDER, entity.gender);
		obj.setVal(VC.BIRTH_DATE, entity.birth_date);
		obj.setVal(VC.NOTE, entity.note);
		return obj;
	}

	/**
	 * Method that saves the specified Entity after validating its data
	 * 
	 * @param objectId
	 * @param e
	 * @param locale
	 * @param svr
	 * @param svw
	 * @return
	 * @throws SvException
	 */
	public List<String> saveObject(long objectId, Entity e, String locale, SvReader svr, SvWriter svw)
			throws SvException {
		List<String> errorsList = checkValidData(objectId, e, locale, svr);
		if (errorsList.isEmpty()) {
			String locationFullName = new DbReader().findLocationFullName(e.location_obj_id, svr);
			if (locationFullName.equals(VC.EMPTY_STRING)) {
				// case when location_obj_id is id of codelist data
				setLocationFields(e, svr);
			} else {
				e.location = locationFullName;
			}
			DbDataObject entity = null;
			if (objectId == 0) {
				entity = new DbDataObject();
				entity.setObjectType(SvReader.getTypeIdByName(VC.ENTITY));
			} else {
				entity = DbReader.getObjectVersion(objectId, VC.ENTITY, true, svr);
			}
			entity = setValues(entity, e);
			svw.saveObject(entity);
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
		return errorsList;
	}

	/**
	 * Method that checks the validity of the Entity's data.
	 * 
	 * @param objectId
	 * @param entity
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<String> checkValidData(long objectId, Entity entity, String locale, SvReader svr) throws SvException {
		List<String> errors = new ArrayList<String>(0);
		// register new Entity
		if (objectId == 0) {
			if (!DbReader.checkUniqueData(VC.ENTITY, VC.IDENTITY_CODE, entity.identity_code, svr))
				errors.add(I18n.getText(locale, VC.dala_error_identity_code_unique_value));
			if (entity.entity_type.equals(VC.codeValue_1)
					&& !DbReader.checkIdentityCodeLength(entity.identity_code, svr)) {
				errors.add(I18n.getText(locale, VC.dala_error_identity_code_limitation));
			}
		} else {
			// edit Entity
			DbDataObject dbo = DbReader.getObjectVersion(objectId, VC.ENTITY, true, svr);
			if (!dbo.getVal(VC.IDENTITY_CODE).toString().equals(entity.identity_code)) {
				if (!DbReader.checkUniqueData(VC.ENTITY, VC.IDENTITY_CODE, entity.identity_code, svr))
					errors.add(I18n.getText(locale, VC.dala_error_identity_code_unique_value));
			}
			if (dbo.getVal(VC.ENTITY_TYPE).equals(VC.codeValue_1)
					&& !DbReader.checkIdentityCodeLength(entity.identity_code, svr)) {
				errors.add(I18n.getText(locale, VC.dala_error_identity_code_limitation));
			}
		}
		String checkIfEntityAgeIsCorrect = checkIfEntityAgeIsCorrect(entity, locale);
		if (checkIfEntityAgeIsCorrect != null) {
			errors.add(checkIfEntityAgeIsCorrect);
		}
		ArrayList<String> mandatoryFields = new ArrayList<String>();
		if (entity.entity_type.equals("1")) {
			mandatoryFields.add(VC.SURNAME);
		}
		mandatoryFields.add(VC.ENTITY_TYPE);
		mandatoryFields.add(VC.IDENTITY_CODE);
		mandatoryFields.add(VC.ENTITY_NAME);
		mandatoryFields.add(VC.LOCATION);
		for (String tempMandatoryField : mandatoryFields) {
			DbDataObject dboField = SvReader.getFieldByName(VC.DISASTER_CLAIM, tempMandatoryField);
			if (Entity.getValue(entity, tempMandatoryField) == null) {
				errors.add(I18n.getText(locale, dboField.getAsString(VC.LABEL_CODE)) + " "
						+ I18n.getText(locale, VC.dala_error_mandatory_field));
			}
		}
		if (entity.birth_date != null) {
			if (DbReader.isFutureDate(entity.birth_date)) {
				errors.add(I18n.getText(locale, VC.dala_error_future_birth_date));
			}
		}
		return errors;
	}

	public static boolean containsOnlyDigits(String str) {
		boolean result = true;
		if (str == null || str == "") {
			result = false;
			return result;
		}
		for (int i = 0; i < str.length(); i++) {
			if (str.charAt(i) < '0' && str.charAt(i) > '9') {
				result = false;
				break;
			}
		}
		return result;
	}

	/**
	 * Method that checks if the current Entity and the provided DbDataObject entity
	 * are different
	 * 
	 * @param entityObject
	 * @param entity
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public boolean checkIfEntitiesAreDifferent(Entity entityObject, DbDataObject entity, SvReader svr)
			throws SvException {
		boolean haveChanges = false;

		DbDataArray fields = SvCore.getFields(SvCore.getTypeIdByName(VC.ENTITY));
		for (DbDataObject field : fields.getItems()) {
			String fieldName = field.getVal(VC.FIELD_NAME).toString();
			if (!fieldName.equals(VC.PKID) && !fieldName.equals(VC.IDENTITY_CODE) && !fieldName.equals(VC.LOCATION)
					&& !fieldName.equals(VC.LOCATION_OBJ_ID) && !fieldName.equals(VC.NOTE)) {
				if (!Objects.isNull(entity.getVal(fieldName))) {
					Object value = getValue(entityObject, fieldName);
					if (!Objects.isNull(value)) {
						if (!value.equals(entity.getVal(fieldName))) {
							haveChanges = true;
							break;
						}
					}
				} else if (!Objects.isNull(getValue(entityObject, fieldName))) {
					haveChanges = true;
					break;
				}
			}
		}
		return haveChanges;
	}

	/**
	 * Method that checks the validity of the Entity's data.
	 * 
	 * @param entity
	 * @param locale
	 * @return
	 * @throws SvException
	 */
	public String checkIfEntityAgeIsCorrect(Entity entity, String locale) throws SvException {
		String result = null;
		LocalDate currentDate = LocalDate.now();
		Date entityBirthOrEstablishmentDate = entity.birth_date;
		if (entityBirthOrEstablishmentDate != null) {
			LocalDate entityBirthOrEstablishmentDateCasted = entityBirthOrEstablishmentDate.toLocalDate();
			int age = Period.between(entityBirthOrEstablishmentDateCasted, currentDate).getYears();
			if (entity.entity_type.equals("1") && (age < VC.PHYSICAL_ENTITY_MIN_AGE)) {// case for physical
				result = I18n.getText(locale, VC.dala_error_physicalEntityCanNotBeYoungerThan18);
			} else if (entity.entity_type.equals("2") && (age >= VC.LEGAL_ENTITY_MAX_AGE)) { // case for legalF
				result = I18n.getText(locale, VC.dala_error_legalEntityCanNotBeOlderThan100);
			}
		}
		return result;
	}

	/**
	 * Method that sets the location fields for a given Entity object based on its
	 * location object ID.
	 * 
	 * @param e
	 * @param svr
	 * @throws SvException
	 */
	private void setLocationFields(Entity e, SvReader svr) throws SvException {
		DbReader dbr = new DbReader();
		String fieldName = VC.EMPTY_STRING;
		Long locationObjId = 0L;
		String locationFullName = VC.EMPTY_STRING;
		String level = VC.EMPTY_STRING;
		DbDataObject locationCodes = svr.getObjectById(e.location_obj_id, svCONST.OBJECT_TYPE_CODE, null);
		if (!Objects.isNull(locationCodes)) {
			String parent_code_value = locationCodes.getVal(VC.PARENT_CODE_VALUE).toString();

			switch (parent_code_value) {
			case VC.STATE:
				level = VC.codeValue_1;
				fieldName = VC.LEVEL_1;
				break;
			case VC.REGION:
				level = VC.codeValue_2;
				fieldName = VC.LEVEL_2;
				break;
			case VC.MUNICIPALITY:
				level = VC.codeValue_3;
				fieldName = VC.LEVEL_3;
				break;
			case VC.COMMUNITY:
				level = VC.codeValue_4;
				fieldName = VC.LEVEL_4;
				break;
			default:
				break;
			}
			locationObjId = dbr.findLocationObject(fieldName, locationCodes.getVal(VC.CODE_VALUE).toString(), level,
					svr);
			locationFullName = dbr.findLocationFullName(locationObjId, svr);
		}
		e.location_obj_id = locationObjId;
		e.location = locationFullName;
	}

}