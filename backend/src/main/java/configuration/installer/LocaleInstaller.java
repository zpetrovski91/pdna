package configuration.installer;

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

public class LocaleInstaller {

	static final Logger log4j = SvConf.getLogger(LocationInstaller.class);

	/**
	 * Method that creates Locale if it does not exist
	 * 
	 * @param svr
	 * @throws SvException
	 */
	public DbDataObject createLocaleIfNotExist(String lang, String country, String locale_id, SvReader svr,
			SvWriter svw, Boolean shouldCommit) throws SvException {
		DbDataObject dboLocale = checkIfLocaleExistsInDb(lang, country, locale_id, svr);
		if (dboLocale.getObjectId() == 0L) {
			dboLocale = new DbDataObject();
			dboLocale.setObjectType(SvReader.getTypeIdByName(VC.SVAROG_LOCALES));
			dboLocale.setVal(VC.LANGUAGE, lang);
			dboLocale.setVal(VC.COUNTRY, country);
			dboLocale.setVal(VC.LOCALE_ID, locale_id);
			log4j.info("Locale " + locale_id + " is created successfully.");
			svw.saveObject(dboLocale);
			if (shouldCommit) {
				svw.dbCommit();
			}
		} else {
			log4j.info("Locale " + locale_id + " already exists.");
		}
		return dboLocale;
	}

	/**
	 * Method for checking if locale already exists
	 * 
	 * @param lang
	 * @param country
	 * @param locale_id
	 * @param svr
	 */
	public DbDataObject checkIfLocaleExistsInDb(String lang, String country, String locale_id, SvReader svr)
			throws SvException {
		DbDataArray locale = null;
		DbDataObject result = new DbDataObject();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.LANGUAGE, DbSearchCriterion.DbCompareOperand.EQUAL, lang);
		DbSearchCriterion dbCrit2 = new DbSearchCriterion(VC.COUNTRY, DbSearchCriterion.DbCompareOperand.EQUAL,
				country);
		DbSearchCriterion dbCrit3 = new DbSearchCriterion(VC.LOCALE_ID, DbSearchCriterion.DbCompareOperand.EQUAL,
				locale_id);
		dbse.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2).addDbSearchItem(dbCrit3);
		locale = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.SVAROG_LOCALES), null, 0, 0);
		if (!locale.isEmpty()) {
			result = locale.getItems().get(0);
		}
		return result;
	}
}