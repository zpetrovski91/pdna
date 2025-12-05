package configuration.installer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import org.apache.logging.log4j.Logger;

import com.prtech.pdna.VC;
import com.prtech.svarog.SvConf;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchExpression;

public class CoordinatesInstaller {
	static final Logger log4j = SvConf.getLogger(LocationInstaller.class);

	/**
	 * Method for importing Coordinates to locations in db
	 * 
	 * @param path         - the absolute path of the source file
	 * @param svr          - Svarog SvReader instance
	 * @param svw          - Svarog SvWriter instance
	 * @param shouldCommit - boolean variable that indicates if the changes should
	 *                     be committed
	 */
	public void importCoordinatesToLocationsFromCSV(String path, SvReader svr, SvWriter svw, Boolean shouldCommit)
			throws IOException, SvException {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new FileReader(path));
			DbDataArray finalDbDataArray = new DbDataArray();
			String line = "";
			String[] row;
			String village;
			String latitude;
			String longitude;
			int commitCount = 100;
			while ((line = reader.readLine()) != null) {
				row = line.split(",");
				village = row[0];
				latitude = row[1];
				longitude = row[2];
				finalDbDataArray.addDataItem(addCoordinatesToExistingLocation(latitude, longitude, village, svr, svw));
				if (finalDbDataArray.size() == commitCount) {
					svw.saveObject(finalDbDataArray, true);
					finalDbDataArray = new DbDataArray();
				}
			}
			if (finalDbDataArray.size() > 0) {
				svw.saveObject(finalDbDataArray, true);
			}
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
	}

	/**
	 * Method for importing Coordinates to locations in db
	 * 
	 * @param path         - the absolute path of the source file
	 * @param svr          - Svarog SvReader instance
	 * @param svw          - Svarog SvWriter instance
	 * @param shouldCommit - boolean variable that indicates if the changes should
	 *                     be committed
	 */
	public void importCoordinatesToRegionsAndStateFromCSV(String path, SvReader svr, SvWriter svw, Boolean shouldCommit)
			throws IOException, SvException {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new FileReader(path));
			DbDataArray finalDbDataArray = new DbDataArray();
			String line = "";
			String[] row;
			String objectId;
			String region;
			String latitude;
			String longitude;
			int commitCount = 50;
			while ((line = reader.readLine()) != null) {
				row = line.split(",");
				objectId = row[0];
				region = row[1];
				latitude = row[2];
				longitude = row[3];
				finalDbDataArray.addDataItem(addCoordinatesToExistingRegionsAndState(latitude, longitude, region,
						Long.valueOf(objectId), svr, svw));
				if (finalDbDataArray.size() == commitCount) {
					svw.saveObject(finalDbDataArray, true);
					finalDbDataArray = new DbDataArray();
				}
			}
			if (finalDbDataArray.size() > 0) {
				svw.saveObject(finalDbDataArray, true);
			}
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
	}

	/**
	 * Method that adds Coordinates to locations if it does not exist
	 * 
	 * @param latitude
	 * @param logitude
	 * @param village
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public DbDataObject addCoordinatesToExistingLocation(String latitude, String longitude, String village,
			SvReader svr, SvWriter svw) throws SvException {
		DbDataObject dboLocation = checkIfLocationExistsInDb(village, svr);
		if (dboLocation.getObjectId() != 0L) {
			dboLocation.setVal(VC.LATITUDE, Double.valueOf(latitude));
			dboLocation.setVal(VC.LONGITUDE, Double.valueOf(longitude));
			log4j.info("Coordinates to location " + village + " are added successfully.");
		} else {
			log4j.info("Coordinates to location " + village + " already exists.");
		}
		return dboLocation;
	}

	/**
	 * Method that adds Coordinates to locations if it does not exist
	 * 
	 * @param latitude
	 * @param logitude
	 * @param region
	 * @param objectId
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public DbDataObject addCoordinatesToExistingRegionsAndState(String latitude, String longitude, String region,
			Long objectId, SvReader svr, SvWriter svw) throws SvException {
		DbDataObject dboLocation = svr.getObjectById(objectId, SvReader.getTypeIdByName(VC.LOCATION), null);
		if (dboLocation.getObjectId() != 0L) {
			dboLocation.setVal(VC.LATITUDE, Double.valueOf(latitude));
			dboLocation.setVal(VC.LONGITUDE, Double.valueOf(longitude));
			log4j.info("Coordinates to location " + region + " are added successfully.");
		} else {
			log4j.info("Coordinates to location " + region + " already exists.");
		}
		return dboLocation;
	}

	/**
	 * Method for checking if location exists
	 * 
	 * @param village
	 * @param svr
	 * @return DbDataObject
	 */
	public DbDataObject checkIfLocationExistsInDb(String village, SvReader svr) throws SvException {
		DbDataArray location = null;
		DbDataObject result = new DbDataObject();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.LEVEL_5, DbSearchCriterion.DbCompareOperand.EQUAL,
				village);
		dbse.addDbSearchItem(dbCrit1);
		location = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
		if (!location.isEmpty()) {
			result = location.getItems().get(0);
		}
		return result;
	}
}