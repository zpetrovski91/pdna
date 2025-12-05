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
public class DALCrops {

	static final Logger log4j = LogManager.getLogger(DALCrops.class.getName());
	public float sod_crops;
	public float lcu_sod_crops;
	public float replacement_value;
	public float sid_seeds;
	public float sid_fertilizer;
	public float sid_pesticides;
	public float area_fully_dstr;
	public float area_partially_dstr;
	public float yield_loss;
	public float tone_loss_production;
	public float replacement_cost;
	public float replanted_income;

	public DALCrops() {
	}

	static DbDataObject setValues(DbDataObject obj, DALCrops dal) {
		obj.setVal(VC.SOD_CROPS, dal.sod_crops);
		obj.setVal(VC.LCU_SOD_CROPS, dal.lcu_sod_crops);
		obj.setVal(VC.REPLACEMENT_VALUE, dal.replacement_value);
		obj.setVal(VC.SID_SEEDS, dal.sid_seeds);
		obj.setVal(VC.SID_FERTILIZER, dal.sid_fertilizer);
		obj.setVal(VC.SID_PESTICIDES, dal.sid_pesticides);
		obj.setVal(VC.AREA_FULLY_DSTR, dal.area_fully_dstr);
		obj.setVal(VC.AREA_PARTIALLY_DSTR, dal.area_partially_dstr);
		obj.setVal(VC.YIELD_LOSS, dal.yield_loss);
		obj.setVal(VC.TONE_LOSS_PRODUCTION, dal.tone_loss_production);
		obj.setVal(VC.REPLACEMENT_COST, dal.replacement_cost);
		obj.setVal(VC.REPLANTED_INCOME, dal.replanted_income);
		return obj;
	}

	static DALCrops setValue(DALCrops dal, String field, Object value) {
		switch (field) {
		case VC.SOD_CROPS:
			dal.sod_crops = Float.parseFloat(value.toString());
			break;
		case VC.LCU_SOD_CROPS:
			dal.lcu_sod_crops = Float.parseFloat(value.toString());
			break;
		case VC.REPLACEMENT_VALUE:
			dal.replacement_value = Float.parseFloat(value.toString());
			break;
		case VC.SID_SEEDS:
			dal.sid_seeds = Float.parseFloat(value.toString());
			break;
		case VC.SID_FERTILIZER:
			dal.sid_fertilizer = Float.parseFloat(value.toString());
			break;
		case VC.SID_PESTICIDES:
			dal.sid_pesticides = Float.parseFloat(value.toString());
			break;
		case VC.AREA_FULLY_DSTR:
			dal.area_fully_dstr = Float.parseFloat(value.toString());
			break;
		case VC.AREA_PARTIALLY_DSTR:
			dal.area_partially_dstr = Float.parseFloat(value.toString());
			break;
		case VC.YIELD_LOSS:
			dal.yield_loss = Float.parseFloat(value.toString());
			break;
		case VC.TONE_LOSS_PRODUCTION:
			dal.tone_loss_production = Float.parseFloat(value.toString());
			break;
		case VC.REPLACEMENT_COST:
			dal.replacement_cost = Float.parseFloat(value.toString());
			break;
		case VC.REPLANTED_INCOME:
			dal.replanted_income = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dal;
	}

	static Object getValue(DALCrops dal, String field) {
		Object o = null;
		switch (field) {
		case VC.SOD_CROPS:
			o = dal.sod_crops;
			break;
		case VC.LCU_SOD_CROPS:
			o = dal.lcu_sod_crops;
			break;
		case VC.REPLACEMENT_VALUE:
			o = dal.replacement_value;
			break;
		case VC.SID_SEEDS:
			o = dal.sid_seeds;
			break;
		case VC.SID_PESTICIDES:
			o = dal.sid_pesticides;
			break;
		case VC.SID_FERTILIZER:
			o = dal.sid_fertilizer;
			break;
		case VC.AREA_FULLY_DSTR:
			o = dal.area_fully_dstr;
			break;
		case VC.AREA_PARTIALLY_DSTR:
			o = dal.area_partially_dstr;
			break;
		case VC.YIELD_LOSS:
			o = dal.yield_loss;
			break;
		case VC.TONE_LOSS_PRODUCTION:
			o = dal.tone_loss_production;
			break;
		case VC.REPLACEMENT_COST:
			o = dal.replacement_cost;
			break;
		case VC.REPLANTED_INCOME:
			o = dal.replanted_income;
			break;
		default:
			break;
		}
		return o;
	}

	public void setValues(DbDataObject subsectorDAL, DbDataObject newDALSubsector) {
		subsectorDAL.setVal(VC.SOD_CROPS, newDALSubsector.getVal(VC.SOD_CROPS));
		subsectorDAL.setVal(VC.LCU_SOD_CROPS, newDALSubsector.getVal(VC.LCU_SOD_CROPS));
		subsectorDAL.setVal(VC.REPLACEMENT_VALUE, newDALSubsector.getVal(VC.REPLACEMENT_VALUE));
		subsectorDAL.setVal(VC.SID_SEEDS, newDALSubsector.getVal(VC.SID_SEEDS));
		subsectorDAL.setVal(VC.SID_FERTILIZER, newDALSubsector.getVal(VC.SID_FERTILIZER));
		subsectorDAL.setVal(VC.SID_PESTICIDES, newDALSubsector.getVal(VC.SID_PESTICIDES));
		subsectorDAL.setVal(VC.AREA_FULLY_DSTR, newDALSubsector.getVal(VC.AREA_FULLY_DSTR));
		subsectorDAL.setVal(VC.AREA_PARTIALLY_DSTR, newDALSubsector.getVal(VC.AREA_PARTIALLY_DSTR));
		subsectorDAL.setVal(VC.YIELD_LOSS, newDALSubsector.getVal(VC.YIELD_LOSS));
		subsectorDAL.setVal(VC.TONE_LOSS_PRODUCTION, newDALSubsector.getVal(VC.TONE_LOSS_PRODUCTION));
		subsectorDAL.setVal(VC.REPLACEMENT_COST, newDALSubsector.getVal(VC.REPLACEMENT_COST));
		subsectorDAL.setVal(VC.REPLANTED_INCOME, newDALSubsector.getVal(VC.REPLANTED_INCOME));
	}

	public void setAllValuesToZero(DbDataObject subsectorDAL) {
		subsectorDAL.setVal(VC.SOD_CROPS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.LCU_SOD_CROPS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.REPLACEMENT_VALUE, new BigDecimal(0L));
		subsectorDAL.setVal(VC.SID_SEEDS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.SID_FERTILIZER, new BigDecimal(0L));
		subsectorDAL.setVal(VC.SID_PESTICIDES, new BigDecimal(0L));
		subsectorDAL.setVal(VC.AREA_FULLY_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.AREA_PARTIALLY_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.YIELD_LOSS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.TONE_LOSS_PRODUCTION, new BigDecimal(0L));
		subsectorDAL.setVal(VC.REPLACEMENT_COST, new BigDecimal(0L));
		subsectorDAL.setVal(VC.REPLANTED_INCOME, new BigDecimal(0L));
	}

}