package objects.basic;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSequence;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

public class Disaster {

	static final Logger log4j = LogManager.getLogger(Disaster.class.getName());
	public String type;
	public String type_codelist;
	public String name;
	public String description;
	public Date date_from;
	public Date date_to;
	public Date date_from_phys;
	public Date date_to_phys;
	public String location;
	public long location_obj_id;
	public String note;
	public String disaster_type_id;
	public String year;
	public float radius;
	public String disaster_code;

	public Disaster() {
	}

	ArrayList<String> disaster_type_codelist = new ArrayList<String>(
			Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8"));
	ArrayList<String> specific_disaster_codelist = new ArrayList<String>(Arrays.asList("101", "102", "103", "104",
			"105", "107", "108", "109", "110", "111", "112", "113", "114", "115", "116", "301", "303", "307", "401",
			"402", "403", "404", "501", "502", "503", "601", "602", "701", "702", "703", "704", "705", "706", "701"));

	public Disaster(String type, String type_codelist, String name, String description, String date_from,
			String date_to, String date_from_phys, String date_to_phys, String location, long location_obj_id,
			String disaster_type_id, String disaster_code, String year, String note) {
		this.type = type;
		this.type_codelist = type_codelist;
		this.name = name;
		this.description = description;
		this.date_from = Date.valueOf(date_from);
		this.date_to = Date.valueOf(date_to);
		this.date_from_phys = Date.valueOf(date_from_phys);
		this.date_to_phys = Date.valueOf(date_to_phys);
		this.location = location;
		this.location_obj_id = location_obj_id;
		this.note = note;
		this.disaster_type_id = disaster_type_id;
		this.year = year;
		this.disaster_code = disaster_code;
	}

	static DbDataObject setValues(DbDataObject obj, DbDataObject disaster) {
		obj.setVal(VC.TYPE, disaster.getVal(VC.TYPE));
		obj.setVal(VC.TYPE_CODELIST, disaster.getVal(VC.TYPE_CODELIST));
		obj.setVal(VC.NAME, disaster.getVal(VC.NAME));
		obj.setVal(VC.DESCRIPTION, disaster.getVal(VC.DESCRIPTION));
		obj.setVal(VC.DATE_FROM, disaster.getVal(VC.DATE_FROM));
		obj.setVal(VC.DATE_TO, disaster.getVal(VC.DATE_TO));
		obj.setVal(VC.DATE_FROM_PHYS, disaster.getVal(VC.DATE_FROM_PHYS));
		obj.setVal(VC.DATE_TO_PHYS, disaster.getVal(VC.DATE_TO_PHYS));
		obj.setVal(VC.LOCATION, disaster.getVal(VC.LOCATION));
		obj.setVal(VC.LOCATION_OBJ_ID, disaster.getVal(VC.LOCATION_OBJ_ID));
		obj.setVal(VC.NOTE, disaster.getVal(VC.NOTE));
		obj.setVal(VC.DISASTER_TYPE_ID, disaster.getVal(VC.DISASTER_TYPE_ID));
		obj.setVal(VC.YEAR, disaster.getVal(VC.YEAR));
		obj.setVal(VC.RADIUS, disaster.getVal(VC.RADIUS));
		obj.setVal(VC.DISASTER_CODE, disaster.getVal(VC.DISASTER_CODE));
		return obj;
	}

	static DbDataObject setValues(DbDataObject obj, Disaster disaster) {
		obj.setVal(VC.TYPE, disaster.type);
		obj.setVal(VC.TYPE_CODELIST, disaster.type_codelist);
		obj.setVal(VC.NAME, disaster.name);
		obj.setVal(VC.DESCRIPTION, disaster.description);
		obj.setVal(VC.DATE_FROM, disaster.date_from);
		obj.setVal(VC.DATE_TO, disaster.date_to);
		obj.setVal(VC.DATE_FROM_PHYS, disaster.date_from_phys);
		obj.setVal(VC.DATE_TO_PHYS, disaster.date_to_phys);
		obj.setVal(VC.LOCATION, disaster.location);
		obj.setVal(VC.LOCATION_OBJ_ID, disaster.location_obj_id);
		obj.setVal(VC.NOTE, disaster.note);
		obj.setVal(VC.DISASTER_TYPE_ID, disaster.disaster_type_id);
		java.time.LocalDate localDate = disaster.date_from.toLocalDate();
		obj.setVal(VC.YEAR, String.valueOf(localDate.getYear()));
		obj.setVal(VC.RADIUS, disaster.radius);
		obj.setVal(VC.DISASTER_CODE, disaster.disaster_code);
		return obj;
	}

	public static Disaster setValue(Disaster disaster, String field, Object value) {
		switch (field) {
		case VC.TYPE:
			disaster.type = value.toString();
			break;
		case VC.TYPE_CODELIST:
			disaster.type_codelist = value.toString();
			break;
		case VC.NAME:
			disaster.name = value.toString();
			break;
		case VC.DESCRIPTION:
			disaster.description = value.toString();
			break;
		case VC.DATE_FROM:
			disaster.date_from = Date.valueOf(value.toString());
			break;
		case VC.DATE_TO:
			disaster.date_to = Date.valueOf(value.toString());
			break;
		case VC.DATE_FROM_PHYS:
			disaster.date_from_phys = Date.valueOf(value.toString());
			break;
		case VC.DATE_TO_PHYS:
			disaster.date_to_phys = Date.valueOf(value.toString());
			break;
		case VC.LOCATION:
			disaster.location = value.toString();
			break;
		case VC.LOCATION_OBJ_ID:
			disaster.location_obj_id = Long.parseLong(value.toString());
			break;
		case VC.NOTE:
			disaster.note = value.toString();
			break;
		case VC.DISASTER_TYPE_ID:
			disaster.disaster_type_id = value.toString();
			break;
		case VC.YEAR:
			disaster.year = value.toString();
			break;
		case VC.RADIUS:
			disaster.radius = Float.parseFloat(value.toString());
			break;
		case VC.DISASTER_CODE:
			disaster.disaster_code = value.toString();
			break;
		default:
			break;
		}
		return disaster;
	}

	static Object getValue(Disaster disaster, String field) {
		Object o = null;
		switch (field) {
		case VC.NAME:
			o = disaster.name;
			break;
		case VC.TYPE:
			o = disaster.type;
			break;
		case VC.TYPE_CODELIST:
			o = disaster.type_codelist;
			break;
		case VC.DESCRIPTION:
			o = disaster.description;
			break;
		case VC.DATE_FROM:
			o = disaster.date_from;
			break;
		case VC.DATE_TO:
			o = disaster.date_to;
			break;
		case VC.LOCATION:
			o = disaster.location;
			break;
		case VC.LOCATION_OBJ_ID:
			o = disaster.location_obj_id;
			break;
		case VC.NOTE:
			o = disaster.note;
			break;
		case VC.DISASTER_TYPE_ID:
			o = disaster.disaster_type_id;
			break;
		case VC.YEAR:
			o = disaster.year;
			break;
		case VC.RADIUS:
			o = disaster.radius;
			break;
		case VC.DISASTER_CODE:
			o = disaster.disaster_code;
			break;
		default:
			break;
		}
		return o;
	}

	/**
	 * Method in which we generate id for the new Disaster
	 * 
	 * @param svr
	 * @return String
	 */
	public String generateDisasterCode(Disaster disaster, SvReader svr) throws SvException {
		String init = disaster.type + "-" + disaster.type_codelist + "-";
		String sequence = VC.EMPTY_STRING;
		String generateId = VC.EMPTY_STRING;
		Long seqId = 0L;
		try (SvSequence svs = new SvSequence(svr.getSessionId())) {
			seqId = svs.getSeqNextVal(init, false);
			Thread.sleep(2);
			sequence = String.format("%04d", Integer.valueOf(seqId.toString()));
			generateId = init + sequence;
			svs.dbCommit();
		} catch (SvException | InterruptedException e) {
			log4j.error(e);
		}
		return generateId;
	}

	public List<String> saveObject(long objectId, Disaster disaster, String locale, SvReader svr, SvWriter svw)
			throws SvException {
		List<String> errorsList = checkValidData(objectId, disaster, locale, true, svr);
		if (errorsList.isEmpty()) {
			disaster.location = new DbReader().findLocationFullName(disaster.location_obj_id, svr);
			DbDataObject disasterObj = null;
			if (objectId == 0) {
				disasterObj = new DbDataObject();
				disasterObj.setObjectType(SvReader.getTypeIdByName(VC.DISASTER));
				disaster.disaster_code = generateDisasterCode(disaster, svr);
				setValue(disaster, VC.DISASTER_CODE, disaster.disaster_code);
			} else {
				disasterObj = DbReader.getObjectVersion(objectId, VC.DISASTER, true, svr);
			}
			disasterObj = setValues(disasterObj, disaster);
			svw.saveObject(disasterObj);
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
		return errorsList;
	}

	public List<String> checkValidData(long objectId, Disaster disaster, String locale, Boolean checkNotNullConstraints,
			SvReader svr) throws SvException {
		List<String> errors = new ArrayList<String>(0);

		if (checkNotNullConstraints) {
			ArrayList<String> mandatoryFields = new ArrayList<String>();
			mandatoryFields.add(VC.NAME);
			mandatoryFields.add(VC.DATE_FROM);
			mandatoryFields.add(VC.DATE_TO);

			for (String tempMandatoryField : mandatoryFields) {
				if (getValue(disaster, tempMandatoryField) == null)
					errors.add("The field: " + tempMandatoryField + " is mandatory.");
			}
			if (DbReader.isFutureDate(disaster.date_from)) {
				errors.add(I18n.getText(locale, VC.dala_error_future_date_not_allowed_dt_from));
			}
			if (DbReader.isPastDate(disaster.date_to)) {
				errors.add(I18n.getText(locale, VC.dala_error_past_date_not_allowed_dt_to));
			}
			if (disaster.date_from_phys != null) {
				if (disaster.date_from_phys.after(disaster.date_from))
					errors.add(I18n.getText(locale, VC.dala_error_dt_phys_after_dt_adm));
			} else {
				disaster.date_from_phys = disaster.date_from;
			}
			if (disaster.date_to_phys != null) {
				if (disaster.date_to_phys.before(disaster.date_from_phys))
					errors.add(I18n.getText(locale, VC.dala_error_dt_to_before_dt_from));
			} else {
				disaster.date_to_phys = disaster.date_to;
			}
			if (!disaster_type_codelist.contains(disaster.type)) {
				errors.add(I18n.getText(locale, VC.dala_error_wrong_disaster_class));
			}

			if (!specific_disaster_codelist.contains(disaster.type_codelist)) {
				errors.add(I18n.getText(locale, VC.dala_error_wrong_disaster_type));
			}

			if (objectId != 0 && errors.isEmpty()) {
				DbDataObject disasterObj = DbReader.getObjectVersion(objectId, VC.DISASTER, true, svr);
				if (disasterObj != null) {
					DbDataArray disasterClaims = svr.getObjectsByParentId(objectId,
							SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null, null, null);
					if (disasterClaims != null && !disasterClaims.isEmpty()) {
						String dateTo = disaster.date_to.toString();
						String today = LocalDate.now().toString();
						int dateToYear = Integer.parseInt(dateTo.split("-")[0]);
						int existingDisasterDateToYear = Integer.parseInt(today.split("-")[0]);
						if (dateToYear - existingDisasterDateToYear > 5) {
							errors.add(I18n.getText(locale, VC.dala_error_date_to_later_5_years));
						} else if (dateToYear - existingDisasterDateToYear == 5) {
							int dateToMOnth = Integer.parseInt(dateTo.split("-")[1]);
							int existingDisasterDateToMonth = Integer.parseInt(today.split("-")[1]);
							int dateToDay = Integer.parseInt(dateTo.split("-")[2]);
							int existingDay = Integer.parseInt(today.split("-")[2]);
							if (dateToMOnth > existingDisasterDateToMonth) {
								errors.add(I18n.getText(locale, VC.dala_error_date_to_later_5_years));
							} else if (dateToMOnth == existingDisasterDateToMonth && dateToDay > existingDay) {
								errors.add(I18n.getText(locale, VC.dala_error_date_to_later_5_years));
							}
						}
						if (errors.isEmpty()) {
							disasterObj.setVal(VC.NAME, disaster.name);
							disasterObj.setVal(VC.TYPE, disaster.type);
							disasterObj.setVal(VC.TYPE_CODELIST, disaster.type_codelist);
							if (disaster.description != null) {
								disasterObj.setVal(VC.DESCRIPTION, disaster.description);
							}
							disasterObj.setVal(VC.DATE_FROM, disaster.date_from);
							disasterObj.setVal(VC.LOCATION, disaster.date_to);
							disasterObj.setVal(VC.LOCATION_OBJ_ID, disaster.location_obj_id);
							disasterObj.setVal(VC.YEAR, disaster.year);

						}
					}
				}
			}
		}
		return errors;
	}
}
