package objects.basic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataObject;

public class Currency {

	static final Logger log4j = LogManager.getLogger(Currency.class.getName());
	public String code;
	public String reason;

	public Currency() {
	}

	public static Currency setValue(Currency currency, String field, Object value) {
		switch (field) {
		case VC.CURRENCY_CODE:
			currency.code = value.toString();
			break;
		case VC.REASON:
			currency.reason = value.toString();
			break;
		default:
			break;
		}
		return currency;
	}

	private DbDataObject setValues(DbDataObject currencyObj, Currency currency) {
		currencyObj.setVal(VC.CURRENCY_CODE, currency.code);
		currencyObj.setVal(VC.REASON, currency.reason);
		return currencyObj;
	}

	public void saveObject(Currency currency, SvWriter svw) throws SvException {
		DbDataObject currencyObj = new DbDataObject();
		currencyObj.setObjectType(SvReader.getTypeIdByName(VC.CURRENCY));
		currencyObj = setValues(currencyObj, currency);
		svw.saveObject(currencyObj);
	}

}
