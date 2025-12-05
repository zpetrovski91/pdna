package configuration.installer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

public class InstallOrgUnits {
	static final Logger log4j = LogManager.getLogger(InstallOrgUnits.class.getName());

	/**
	 * Method for creating new unit types
	 * 
	 * @param unitType - type of the unit to be created
	 * @param name     - name of the unit to be created
	 * @param dbParam  - data object which objectId will be read
	 * @return created DbDataObject
	 * @throws SvException
	 */
	public DbDataObject createUnitType(String unitType, String name, DbDataObject dbParam) throws SvException {
		DbDataObject dbo = new DbDataObject();
		dbo.setObjectType(SvReader.getTypeIdByName(VC.SVAROG_ORG_UNITS));
		dbo.setVal(VC.ORG_UNIT_TYPE, unitType);
		dbo.setVal(VC.NAME, name);
		dbo.setVal(VC.PARENT_OU_ID, dbParam.getObjectId());
		return dbo;
	}

	/**
	 * Method that installs org units according sent parameters
	 * 
	 * @param parentCodeValue
	 * @param orgUnitType
	 * @param parentOrgUnitType
	 * @param limit
	 * @param dbr
	 * @param svr
	 * @param svw
	 * @param shouldCommit
	 * @throws SvException
	 */
	public int installOrgUnits(String parentCodeValue, String orgUnitType, int limit, DbReader dbr, SvReader svr,
			SvWriter svw, boolean shouldCommit) throws SvException {
		int commitCount = 0;
		int counter = 0;
		DbDataObject dboTerrUnit = null;
		DbDataObject dboParentUnit = null;
		DbDataArray unitsForSave = new DbDataArray();
		String codeValue = VC.EMPTY_STRING;
		DbDataArray codes = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_CODE, VC.PARENT_CODE_VALUE,
				parentCodeValue, svr);
		if (codes != null && !codes.isEmpty()) {
			for (DbDataObject code : codes.getItems()) {
				codeValue = code.getVal(VC.CODE_VALUE).toString();
				dboTerrUnit = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME, codeValue, svr);
				if (dboTerrUnit == null) {
					dboParentUnit = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
							codeValue.substring(0, limit), svr);
					if (dboParentUnit != null) {
						dboTerrUnit = createUnitType(orgUnitType, codeValue, dboParentUnit);
						log4j.info("Successfully imported " + orgUnitType + " " + codeValue);
						++counter;
					}
					unitsForSave.addDataItem(dboTerrUnit);
					++commitCount;
				}
				if (commitCount == 100) {
					svw.saveObject(unitsForSave, shouldCommit);
					commitCount = 0;
					unitsForSave = new DbDataArray();
				}
			}
			checkIfDbDataArrayListIsEmptyAndSaveIfNot(unitsForSave, shouldCommit, svw);
		}
		return counter;
	}

	/**
	 * Method that searches SVAROG CODES and creates associated SVAROG ORG UNITS
	 * 
	 * @param svr
	 * @param svw
	 * @param shouldCommit
	 * @throws SvException
	 */
	public void importOrganizationalUnit(SvReader svr, SvWriter svw, Boolean shouldCommit) throws SvException {
		int importedRegions = 0;
		int importedMunics = 0;
		int importedCommuns = 0;
		int importedVillages = 0;
		DbDataObject dboRegion = null;
		DbDataArray regionCodes = null;
		DbDataArray regionsForSave = new DbDataArray();
		String codeValue = VC.EMPTY_STRING;
		DbReader dbr = new DbReader();
		DbDataObject dboHeadQuarter = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
				VC.HEADQUARTER, svr);
		if (dboHeadQuarter != null) {
			regionCodes = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_CODE, VC.PARENT_CODE_VALUE, VC.REGION,
					svr);
			if (regionCodes != null && !regionCodes.isEmpty()) {
				for (DbDataObject region : regionCodes.getItems()) {
					codeValue = region.getVal(VC.CODE_VALUE).toString();
					dboRegion = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME, codeValue,
							svr);
					if (dboRegion == null) {
						dboRegion = createUnitType(VC.REGIONAL_OFFICE, codeValue, dboHeadQuarter);
						regionsForSave.addDataItem(dboRegion);
						++importedRegions;
					}
				}
				checkIfDbDataArrayListIsEmptyAndSaveIfNot(regionsForSave, shouldCommit, svw);
			}
			importedMunics = installOrgUnits(VC.MUNICIPALITY, VC.MUNICIPALITY_OFFICE, 4, dbr, svr, svw, shouldCommit);
			importedCommuns = installOrgUnits(VC.COMMUNITY, VC.COMMUNITY_OFFICE, 6, dbr, svr, svw, shouldCommit);
			importedVillages = installOrgUnits(VC.VILLAGE, VC.VILLAGE_OFFICE, 8, dbr, svr, svw, shouldCommit);
			log4j.info("Number of succefully imported regions : " + importedRegions);
			log4j.info("Number of succefully imported municipalities : " + importedMunics);
			log4j.info("Number of succefully imported communities : " + importedCommuns);
			log4j.info("Number of succefully imported villages : " + importedVillages);
		}
	}

	public void checkIfDbDataArrayListIsEmptyAndSaveIfNot(DbDataArray dbArr, Boolean shouldCommit, SvWriter svw)
			throws SvException {
		if (!dbArr.isEmpty()) {
			svw.saveObject(dbArr);
			if (shouldCommit) {
				svw.dbCommit();
			}
		}
	}
}
