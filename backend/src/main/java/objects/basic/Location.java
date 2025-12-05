package objects.basic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map.Entry;

import javax.ws.rs.core.MultivaluedMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.DbWriter;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataObject;

public class Location {
	static final Logger log4j = LogManager.getLogger(Location.class.getName());
	public String level;
	public String level1;
	public String level2;
	public String level3;
	public String level4;
	public String level5;
	public String level6;
	public String custom;
	public float latitude;
	public float longitude;
	public String localeId;
	public Long externalId;

	public Location() {

	}

	public Location(MultivaluedMap<String, String> formVals) {
		if (formVals != null)
			for (Entry<String, List<String>> entry : formVals.entrySet()) {
				if (entry.getKey() != null && !entry.getKey().isEmpty()) {
					setValue(entry.getKey(), entry.getValue().get(0));
				}
			}
		if (Objects.isNull(level)) {
			setLevel();
		}
		if (Objects.isNull(localeId)) {
			localeId = "en_US";
		}

	}

	private void setLevel() {
		int level = 0;
		if (!Objects.isNull(level6)) {
			level = 6;
		} else if (!Objects.isNull(level5)) {
			level = 5;
		} else if (!Objects.isNull(level4)) {
			level = 4;
		} else if (!Objects.isNull(level3)) {
			level = 3;
		} else if (!Objects.isNull(level2)) {
			level = 2;
		} else if (!Objects.isNull(level1)) {
			level = 1;
		}
		if (!Objects.isNull(custom)) {
			level++;
		}

		if (level != 0) {
			this.level = String.valueOf(level);
		}
	}

	static DbDataObject setValues(DbDataObject obj, Location location) {
		obj.setVal(VC.LEVEL, location.level);
		obj.setVal(VC.LEVEL_1, location.level1);
		obj.setVal(VC.LEVEL_2, location.level2);
		obj.setVal(VC.LEVEL_3, location.level3);
		obj.setVal(VC.LEVEL_4, location.level4);
		obj.setVal(VC.LEVEL_5, location.level5);
		obj.setVal(VC.LEVEL_6, location.level6);
		obj.setVal(VC.LATITUDE, location.latitude);
		obj.setVal(VC.LONGITUDE, location.longitude);
		obj.setVal(VC.EXTERNAL_ID, location.externalId);
		return obj;
	}

	public void setValue(String field, Object value) {
		switch (field) {
		case VC.LEVEL:
			level = value.toString();
			break;
		case VC.LEVEL_1:
			level1 = value.toString();
			break;
		case VC.LEVEL_2:
			level2 = value.toString();
			break;
		case VC.LEVEL_3:
			level3 = value.toString();
			break;
		case VC.LEVEL_4:
			level4 = value.toString();
			break;
		case VC.LEVEL_5:
			level5 = value.toString();
			break;
		case VC.LEVEL_6:
			level6 = value.toString();
			break;
		case VC.CUSTOM_NAME:
			custom = value.toString();
			break;
		case VC.LATITUDE:
			latitude = Float.parseFloat(value.toString());
			break;
		case VC.LONGITUDE:
			longitude = Float.parseFloat(value.toString());
			break;
		case VC.LOCALE_ID:
			localeId = value.toString();
			break;
		case VC.EXTERNAL_ID:
			externalId = Long.parseLong(value.toString());
			break;
		default:
			break;
		}
	}

	public List<String> saveNewLocation(long objectId, DbReader dbr, DbWriter dbw, SvReader svr, SvWriter svw)
			throws Exception {
		List<String> errorsList = new ArrayList<>();
		if (objectId == 0L) {
			if (!Objects.isNull(level)) {
				if (Integer.parseInt(level) <= 6) {
					String lastLocationCode = VC.EMPTY_STRING;
					String nextLocationParenCodeValue = VC.EMPTY_STRING;
					String nextLocationLabelCodeStartWith = VC.EMPTY_STRING;
					String nextLocationFieldName = "LEVEL_" + level;

					switch (level) {
					case VC.codeValue_1:
						nextLocationParenCodeValue = VC.STATE;
						nextLocationLabelCodeStartWith = "state_";
						lastLocationCode = VC.EMPTY_STRING;
						break;
					case VC.codeValue_2:
						nextLocationParenCodeValue = VC.REGION;
						nextLocationLabelCodeStartWith = "region_";
						lastLocationCode = level1;
						break;
					case VC.codeValue_3:
						nextLocationParenCodeValue = VC.MUNICIPALITY;
						nextLocationLabelCodeStartWith = "munic_";
						lastLocationCode = level2;
						break;
					case VC.codeValue_4:
						nextLocationParenCodeValue = VC.COMMUNITY;
						nextLocationLabelCodeStartWith = "comm_";
						lastLocationCode = level3;
						break;
					case VC.codeValue_5:
						nextLocationParenCodeValue = VC.LOCATION_LEVEL_5;
						nextLocationLabelCodeStartWith = "lvl5_";
						lastLocationCode = level4;
						break;
					case VC.codeValue_6:
						nextLocationParenCodeValue = VC.LOCATION_LEVEL_6;
						nextLocationLabelCodeStartWith = "lvl6_";
						lastLocationCode = level5;
						break;
					default:
						break;
					}

					// create & save label and code
					String nextLocationCode = dbr.generateLocationCode(nextLocationParenCodeValue, lastLocationCode,
							svr);
					String nextLocationLabelCode = nextLocationLabelCodeStartWith + nextLocationCode;
					dbw.createCustomLabel(nextLocationLabelCode, custom, localeId, svr, svw);
					dbw.createCustomCode(nextLocationCode, nextLocationLabelCode, nextLocationParenCodeValue, dbr, svr,
							svw);

					// create & save location
					DbDataObject newLocation = new DbDataObject();
					newLocation.setObjectType(SvReader.getTypeIdByName(VC.LOCATION));
					newLocation.setVal(VC.LEVEL, level);
					newLocation.setVal(VC.LEVEL_1, level1);
					newLocation.setVal(VC.LEVEL_2, level2);
					newLocation.setVal(VC.LEVEL_3, level3);
					newLocation.setVal(VC.LEVEL_4, level4);
					newLocation.setVal(VC.LEVEL_5, level5);
					newLocation.setVal(VC.LEVEL_6, level6);
					if (latitude != 0 && longitude != 0) {
						newLocation.setVal(VC.LATITUDE, latitude);
						newLocation.setVal(VC.LONGITUDE, longitude);
					}
					newLocation.setVal(nextLocationFieldName, nextLocationCode);
					svw.saveObject(newLocation);

				}
			} else {
				errorsList.add("Missing level value !");
			}
		} else {
			// edit only latitude and longitude
			if (!Objects.isNull(latitude) && !Objects.isNull(longitude)) {
				DbDataObject locationObj = svr.getObjectById(objectId, SvReader.getTypeIdByName(VC.LOCATION), null);
				if (!Objects.isNull(locationObj)) {
					if (latitude != 0 && longitude != 0) {
						locationObj.setVal(VC.LATITUDE, latitude);
						locationObj.setVal(VC.LONGITUDE, longitude);
						locationObj.setVal(VC.EXTERNAL_ID, externalId);
					}
					svw.saveObject(locationObj);
				}
			}
		}
		return errorsList;
	}
}
