package objects.calculation;

import java.math.BigDecimal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.VC;
import com.prtech.svarog_common.DbDataObject;

/**
 * Class that used the old DAL architecture, replaced with DL_CUMULATIVE
 * architecture
 * 
 */
@Deprecated
public class DALFisheries {

	static final Logger log4j = LogManager.getLogger(DALFisheries.class.getName());
	public float sd_fish_and_products;
	public float fshng_boats_dstr_ssp;
	public float fshng_boats_dstr_lsp;
	public float average_daily_fcpb;
	public float days_no_embarkment;
	public float tone_production_loss;

	public DALFisheries() {
	}

	static DbDataObject setValues(DbDataObject obj, DALFisheries dal) {
		obj.setVal(VC.SD_FISH_AND_PRODUCTS, dal.sd_fish_and_products);
		obj.setVal(VC.FSHNG_BOATS_DSTR_SSP, dal.fshng_boats_dstr_ssp);
		obj.setVal(VC.FSHNG_BOATS_DSTR_LSP, dal.fshng_boats_dstr_lsp);
		obj.setVal(VC.AVERAGE_DAILY_FCPB, dal.average_daily_fcpb);
		obj.setVal(VC.DAYS_NO_EMBARKMENT, dal.days_no_embarkment);
		obj.setVal(VC.TONE_PRODUCTION_LOSS, dal.tone_production_loss);
		return obj;
	}

	static DALFisheries setValue(DALFisheries dal, String field, Object value) {
		switch (field) {
		case VC.SD_FISH_AND_PRODUCTS:
			dal.sd_fish_and_products = Float.parseFloat(value.toString());
			break;
		case VC.FSHNG_BOATS_DSTR_SSP:
			dal.fshng_boats_dstr_ssp = Float.parseFloat(value.toString());
			break;
		case VC.FSHNG_BOATS_DSTR_LSP:
			dal.fshng_boats_dstr_lsp = Float.parseFloat(value.toString());
			break;
		case VC.AVERAGE_DAILY_FCPB:
			dal.average_daily_fcpb = Float.parseFloat(value.toString());
			break;
		case VC.DAYS_NO_EMBARKMENT:
			dal.days_no_embarkment = Float.parseFloat(value.toString());
			break;
		case VC.TONE_PRODUCTION_LOSS:
			dal.tone_production_loss = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dal;
	}

	static Object getValue(DALFisheries dal, String field) {
		Object o = null;
		switch (field) {
		case VC.SD_FISH_AND_PRODUCTS:
			o = dal.sd_fish_and_products;
			break;
		case VC.FSHNG_BOATS_DSTR_SSP:
			o = dal.fshng_boats_dstr_ssp;
			break;
		case VC.FSHNG_BOATS_DSTR_LSP:
			o = dal.fshng_boats_dstr_lsp;
			break;
		case VC.AVERAGE_DAILY_FCPB:
			o = dal.average_daily_fcpb;
			break;
		case VC.DAYS_NO_EMBARKMENT:
			o = dal.days_no_embarkment;
			break;
		case VC.TONE_PRODUCTION_LOSS:
			o = dal.tone_production_loss;
			break;
		default:
			break;
		}
		return o;
	}

	public void setValues(DbDataObject subsectorDAL, DbDataObject newDALSubsector) {
		subsectorDAL.setVal(VC.SD_FISH_AND_PRODUCTS, newDALSubsector.getVal(VC.SD_FISH_AND_PRODUCTS));
		subsectorDAL.setVal(VC.FSHNG_BOATS_DSTR_SSP, newDALSubsector.getVal(VC.FSHNG_BOATS_DSTR_SSP));
		subsectorDAL.setVal(VC.FSHNG_BOATS_DSTR_LSP, newDALSubsector.getVal(VC.FSHNG_BOATS_DSTR_LSP));
		subsectorDAL.setVal(VC.AVERAGE_DAILY_FCPB, newDALSubsector.getVal(VC.AVERAGE_DAILY_FCPB));
		subsectorDAL.setVal(VC.DAYS_NO_EMBARKMENT, newDALSubsector.getVal(VC.DAYS_NO_EMBARKMENT));
		subsectorDAL.setVal(VC.TONE_PRODUCTION_LOSS, newDALSubsector.getVal(VC.TONE_PRODUCTION_LOSS));
	}

	public void setAllValuesToZero(DbDataObject subsectorDAL) {
		subsectorDAL.setVal(VC.SD_FISH_AND_PRODUCTS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.FSHNG_BOATS_DSTR_SSP, new BigDecimal(0L));
		subsectorDAL.setVal(VC.FSHNG_BOATS_DSTR_LSP, new BigDecimal(0L));
		subsectorDAL.setVal(VC.AVERAGE_DAILY_FCPB, new BigDecimal(0L));
		subsectorDAL.setVal(VC.DAYS_NO_EMBARKMENT, new BigDecimal(0L));
		subsectorDAL.setVal(VC.TONE_PRODUCTION_LOSS, new BigDecimal(0L));
	}

}