package objects.basic;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvLink;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.pdna.DbReader;
import com.prtech.pdna.DbWriter;
import com.prtech.pdna.VC;
import com.prtech.pdna.Validations;

/**
 * A Class that represents the OO model for DISASTER CLAIM object
 * 
 *
 */
public class DisasterClaim {

	static final Logger log4j = LogManager.getLogger(DisasterClaim.class.getName());
	public String disaster_claim_id; // unique value
	public long disaster_id;
	public long parent_id;
	public String disaster_name;
	public Date dt_received;
	public String location;
	public long location_obj_id;
	public String target;
	public String note;

	// Entity
	public String name;
	public String surname;
	public String type; // nvarchar(1) physical/legal
	public String identity_code;
	public String entity_location;
	public long entity_location_obj_id;
	public String address;
	public String state_registration_id;
	public String bpg;
	public String phone;
	public String mobile;
	public String additional_name;
	public String gender;
	public Date birth_date;
	public String entity_note;
	public long entity_object_id;

	public DisasterClaim() {
	}

	public DisasterClaim(String disaster_claim_id, long disaster_id, String disaster_name, String date, String location,
			Long location_obj_id, String target, String note) {
		this.disaster_id = disaster_id;
		this.disaster_claim_id = disaster_claim_id;
		this.disaster_name = disaster_name;
		this.dt_received = Date.valueOf(date);
		this.location = location;
		this.location_obj_id = location_obj_id;
		this.target = target;
		this.note = note;
	}

	static DbDataObject setValues(DbDataObject obj, DisasterClaim disasterClaim) {
		obj.setVal(VC.DISASTER_CLAIM_ID, disasterClaim.disaster_claim_id);
		obj.setVal(VC.DISASTER_NAME, disasterClaim.disaster_name);
		obj.setVal(VC.DISASTER_ID, disasterClaim.disaster_id);
		obj.setVal(VC.DT_RECEIVED, disasterClaim.dt_received);
		obj.setVal(VC.LOCATION, disasterClaim.location);
		obj.setVal(VC.LOCATION_OBJ_ID, disasterClaim.location_obj_id);
		obj.setVal(VC.NOTE, disasterClaim.note);
		obj.setVal(VC.TARGET, disasterClaim.target);
		obj.setParentId(disasterClaim.parent_id);
		return obj;
	}

	public static DisasterClaim setValue(DisasterClaim disasterClaim, String field, Object value) {
		switch (field) {
		case VC.DISASTER_CLAIM_ID:
			disasterClaim.disaster_claim_id = value.toString();
			break;
		case VC.DISASTER_ID:
			disasterClaim.disaster_id = Integer.parseInt(value.toString());
			disasterClaim.parent_id = Integer.parseInt(value.toString());
			break;
		case VC.DISASTER_NAME:
			disasterClaim.disaster_name = value.toString();
			break;
		case VC.DT_RECEIVED:
			disasterClaim.dt_received = Date.valueOf(value.toString());
			break;
		case VC.LOCATION:
		case VC.DC_LOCATION:
			disasterClaim.location = value.toString();
			break;
		case VC.LOCATION_OBJ_ID:
		case VC.DC_LOCATION_OBJ_ID:
			disasterClaim.location_obj_id = Long.parseLong(value.toString());
			break;
		case VC.NOTE:
			disasterClaim.note = value.toString();
			break;
		case VC.TARGET:
			disasterClaim.target = value.toString();
			break;
		case VC.ENTITY_NAME:
		case VC.NAME:
		case VC.E_NAME:
			disasterClaim.name = value.toString();
			break;
		case VC.SURNAME:
			disasterClaim.surname = value.toString();
			break;
		case VC.TYPE:
		case VC.ENTITY_TYPE:
			disasterClaim.type = value.toString();
			break;
		case VC.IDENTITY_CODE:
			disasterClaim.identity_code = value.toString();
			break;
		case VC.E_LOCATION:
			disasterClaim.entity_location = value.toString();
			break;
		case VC.E_LOCATION_OBJ_ID:
			disasterClaim.entity_location_obj_id = Long.parseLong(value.toString());
			break;
		case VC.ADDRESS:
			disasterClaim.address = value.toString();
			break;
		case VC.STATE_REGISTRATION_ID:
			disasterClaim.state_registration_id = value.toString();
			break;
		case VC.BPG:
			disasterClaim.bpg = value.toString();
			break;
		case VC.PHONE:
			disasterClaim.phone = value.toString();
			break;
		case VC.MOBILE:
			disasterClaim.mobile = value.toString();
			break;
		case VC.ADDITIONAL_NAME:
			disasterClaim.additional_name = value.toString();
			break;
		case VC.GENDER:
			disasterClaim.gender = value.toString();
			break;
		case VC.BIRTH_DATE:
			disasterClaim.birth_date = Date.valueOf(value.toString());
			break;
		case VC.E_NOTE:
			disasterClaim.note = value.toString();
			break;
		case VC.ENTITY_OBJ_ID:
			disasterClaim.entity_object_id = Long.parseLong(value.toString());
			break;
		case VC.PARENT_ID:
			disasterClaim.parent_id = Long.parseLong(value.toString());
			break;
		default:
			break;
		}
		return disasterClaim;
	}

	static Object getValue(DisasterClaim disasterClaim, String field) {
		Object o = null;
		switch (field) {
		case VC.DISASTER_CLAIM_ID:
			o = disasterClaim.disaster_claim_id;
			break;
		case VC.DISASTER_ID:
			o = disasterClaim.disaster_id;
			break;
		case VC.DISASTER_NAME:
			o = disasterClaim.disaster_name;
			break;
		case VC.DT_RECEIVED:
			o = disasterClaim.dt_received;
			break;
		case VC.LOCATION:
			o = disasterClaim.location;
			break;
		case VC.LOCATION_OBJ_ID:
			o = disasterClaim.location_obj_id;
			break;
		case VC.NOTE:
			o = disasterClaim.note;
			break;
		case VC.TARGET:
			o = disasterClaim.target;
			break;
		case VC.IDENTITY_CODE:
			o = disasterClaim.identity_code;
			break;
		case VC.ENTITY_OBJ_ID:
			o = disasterClaim.entity_object_id;
			break;
		case VC.PARENT_ID:
			o = disasterClaim.parent_id;
			break;
		default:
			break;
		}
		return o;
	}

	public List<String> saveObject(long objectId, DisasterClaim dc, String locale, DbWriter dbw, SvReader svr,
			SvWriter svw) throws SvException {
		DbReader dbr = new DbReader();
		Validations val = new Validations();
		List<String> dataList = checkValidData(dc, true, locale, svr);
		DbDataArray assetClaims = new DbDataArray();
		String location = VC.EMPTY_STRING;
		Long locationObjId = 0L;
		if (dataList.isEmpty()) {
			// setLocationFields(dc, svr);
			DbDataObject disasterClaim = null;
			if (objectId == 0) {
				dc.disaster_claim_id = dbw.generateUniqueId(VC.DISASTER_CLAIM, svr);
				setValue(dc, VC.DISASTER_CLAIM_ID, dc.disaster_claim_id);
				disasterClaim = new DbDataObject();
				disasterClaim.setObjectType(SvReader.getTypeIdByName(VC.DISASTER_CLAIM));
				disasterClaim.setStatus(VC.DRAFT);
			} else {
				disasterClaim = DbReader.getObjectVersion(objectId, VC.DISASTER_CLAIM, true, svr);
				assetClaims = svr.getObjectsByParentId(objectId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
				if (assetClaims != null && !assetClaims.isEmpty()) {
					location = disasterClaim.getVal(VC.LOCATION).toString();
					locationObjId = Long.parseLong(disasterClaim.getVal(VC.LOCATION_OBJ_ID).toString());
					dc.location = location;
					dc.location_obj_id = locationObjId;
				}
			}
			disasterClaim = setValues(disasterClaim, dc);
			if (objectId == 0 && !val.checkIfClaimLocationIsSubordineOfDisasterLocation(disasterClaim, svr)) {
				dataList.add(I18n.getText(locale, VC.dala_error_location_must_be_sub_ordine_of_disaster_loc));
				return dataList;
			}

			boolean saveDisasterClaim = false;
			boolean createLinkWithArea = false;
			boolean createLinkWithEntity = false;
			DbDataObject claimLocation = null;
			DbDataObject entity = null;

			if (dc.disaster_claim_id == null) {
				dataList.add(I18n.getText(locale, VC.dala_error_disaster_claim_id_not_generated));
			} else {
				if (objectId == 0) {
					if (dc.target.equals(VC.codeValue_1)) {
						if (dc.entity_object_id != 0L) {
							entity = svr.getObjectById(dc.entity_object_id, SvReader.getTypeIdByName(VC.ENTITY), null);
							if (!Objects.isNull(entity)) {
								saveDisasterClaim = true;
								createLinkWithEntity = true;
							}
						} else if (DisasterClaim.getValue(dc, VC.IDENTITY_CODE) != null) {
							Entity entityObject = createEntityFromDisasterClaim(dc);
							List<String> entityErrorsList = entityObject.saveObject(0L, entityObject, locale, svr, svw);
							if (entityErrorsList.isEmpty()) {
								DbDataArray entities = dbr.searchForObjects(SvReader.getTypeIdByName(VC.ENTITY),
										VC.IDENTITY_CODE, dc.identity_code, svr);
								if (!entities.isEmpty()) {
									entity = entities.get(0);
									saveDisasterClaim = true;
									createLinkWithEntity = true;
								}
							} else if (entityErrorsList.size() == 1
									&& (entityErrorsList.get(0).contains(I18n.getText(locale, "entity.identity_code")
											+ " " + I18n.getText(locale, VC.dala_error_mandatory_field)))) {
								DbDataArray entities = dbr.searchForObjects(SvReader.getTypeIdByName(VC.ENTITY),
										VC.IDENTITY_CODE, dc.identity_code, svr);
								if (!entities.isEmpty()) {
									entity = entities.get(0);
									boolean areDifferent = entityObject.checkIfEntitiesAreDifferent(entityObject,
											entity, svr);
									if (!areDifferent) {
										saveDisasterClaim = true;
										createLinkWithEntity = true;
									} else {
										dataList.add(I18n.getText(locale,
												VC.dala_error_entity_with_that_identity_code_already_exists));
									}
								}
							} else {
								dataList = entityErrorsList;
								log4j.trace("The following validation errors has appeared:");
								for (String error : dataList)
									log4j.trace(error.toString());
							}
						} else {
							dataList.add(I18n.getText(locale, VC.dala_error_missing_entity_basic_data));
						}
					} else if (dc.location_obj_id != 0L) {
						claimLocation = svr.getObjectById(dc.location_obj_id, SvReader.getTypeIdByName(VC.LOCATION),
								null);
						if (claimLocation != null) {
							String claimLocationAreaLevel = claimLocation.getVal(VC.LEVEL).toString();
							switch (claimLocationAreaLevel) {
							case VC.codeValue_1:
							case VC.codeValue_2:
							case VC.codeValue_3:
							case VC.codeValue_4:
							case VC.codeValue_5:
								if (dc.target.equals(String.valueOf(Integer.parseInt(claimLocationAreaLevel) + 1))) {
									saveDisasterClaim = true;
									createLinkWithArea = true;
								}
								break;
							}
						}
					}
					if (saveDisasterClaim) {
						svw.saveObject(disasterClaim);
						DbDataObject savedDisasterClaim = null;
						DbDataArray dba = dbr.searchForObjects(SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
								VC.DISASTER_CLAIM_ID, disasterClaim.getVal(VC.DISASTER_CLAIM_ID).toString(), svr);
						if (dba.size() == 1) {
							savedDisasterClaim = dba.get(0);
							if (createLinkWithArea) {
								DbWriter.linkObjectAndDisasterClaim(savedDisasterClaim.getObjectId(), VC.LOCATION,
										claimLocation.getObjectId(), new SvLink(svr), svr, svw);
							} else if (createLinkWithEntity) {
								DbWriter.linkObjectAndDisasterClaim(savedDisasterClaim.getObjectId(), VC.ENTITY,
										entity.getObjectId(), new SvLink(svr), svr, svw);
							}
						}
					}
				} else {
					svw.saveObject(disasterClaim);
				}
			}
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : dataList)
				log4j.trace(error.toString());
		}
		if (dataList.isEmpty()) {
			dataList.add(dc.disaster_claim_id);
		}
		return dataList;
	}

	private Entity createEntityFromDisasterClaim(DisasterClaim dc) {
		Entity entity = new Entity();
		entity.entity_name = dc.name;
		entity.surname = dc.surname;
		entity.entity_type = dc.type;
		entity.identity_code = dc.identity_code;
		entity.location = dc.entity_location;
		entity.location_obj_id = dc.entity_location_obj_id;
		entity.address = dc.address;
		entity.state_registration_id = dc.state_registration_id;
		entity.bpg = dc.bpg;
		entity.phone = dc.phone;
		entity.mobile = dc.mobile;
		entity.additional_name = dc.additional_name;
		entity.gender = dc.gender;
		entity.birth_date = dc.birth_date;
		entity.note = dc.entity_note;
		return entity;
	}

	public List<String> checkValidData(DisasterClaim disasterClaim, Boolean checkNotNullConstraints, String locale,
			SvReader svr) throws SvException {
		List<String> errors = new ArrayList<String>(0);
		if (checkNotNullConstraints) {
			ArrayList<String> mandatoryFields = new ArrayList<String>();
			// mandatoryFields.add(VC.TARGET);
			mandatoryFields.add(VC.DISASTER_NAME);
			for (String tempMandatoryField : mandatoryFields) {
				DbDataObject dboField = SvReader.getFieldByName(VC.DISASTER_CLAIM, tempMandatoryField);
				if (getValue(disasterClaim, tempMandatoryField) == null)
					errors.add(I18n.getText(locale, dboField.getAsString(VC.LABEL_CODE)) + " "
							+ I18n.getText(locale, VC.dala_error_mandatory_field));
			}
			if (DbReader.isFutureDate(disasterClaim.dt_received)) {
				errors.add(I18n.getText(locale, VC.dala_error_future_date_not_allowed_dt_received));
			}
		}
		return errors;
	}
}