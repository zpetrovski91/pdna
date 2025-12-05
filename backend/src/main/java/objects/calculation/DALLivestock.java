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
public class DALLivestock {

	static final Logger log4j = LogManager.getLogger(DALLivestock.class.getName());
	public float animal_killed;
	public float average_weight_dead;
	public float lcu_animals_killed;
	public float stored_meat_dstr;
	public float stored_milk_dstr;
	public float other_products_dstr;
	public float animals_injured;
	public float meat_production_lost;
	public float milk_production_lost;
	public float other_products_lost;

	public DALLivestock() {
	}

	static DbDataObject setValues(DbDataObject obj, DALLivestock dal) {
		obj.setVal(VC.ANIMALS_KILLED, dal.animal_killed);
		obj.setVal(VC.AVERAGE_WEIGHT_DEAD, dal.average_weight_dead);
		obj.setVal(VC.LCU_ANIMALS_KILLED, dal.lcu_animals_killed);
		obj.setVal(VC.STORED_MEAT_DSTR, dal.stored_meat_dstr);
		obj.setVal(VC.STORED_MILK_DSTR, dal.stored_milk_dstr);
		obj.setVal(VC.OTHER_PRODUCTS_DSTR, dal.other_products_dstr);
		obj.setVal(VC.ANIMALS_INJURED, dal.animals_injured);
		obj.setVal(VC.MEAT_PRODUCTION_LOST, dal.meat_production_lost);
		obj.setVal(VC.MILK_PRODUCTION_LOST, dal.milk_production_lost);
		obj.setVal(VC.OTHER_PRODUCTS_LOST, dal.other_products_lost);
		return obj;
	}

	static DALLivestock setValue(DALLivestock dal, String field, Object value) {
		switch (field) {
		case VC.ANIMALS_KILLED:
			dal.animal_killed = Float.parseFloat(value.toString());
			break;
		case VC.AVERAGE_WEIGHT_DEAD:
			dal.average_weight_dead = Float.parseFloat(value.toString());
			break;
		case VC.LCU_ANIMALS_KILLED:
			dal.lcu_animals_killed = Float.parseFloat(value.toString());
			break;
		case VC.STORED_MEAT_DSTR:
			dal.stored_meat_dstr = Float.parseFloat(value.toString());
			break;
		case VC.STORED_MILK_DSTR:
			dal.stored_milk_dstr = Float.parseFloat(value.toString());
			break;
		case VC.OTHER_PRODUCTS_DSTR:
			dal.other_products_dstr = Float.parseFloat(value.toString());
			break;
		case VC.ANIMALS_INJURED:
			dal.animals_injured = Float.parseFloat(value.toString());
			break;
		case VC.MEAT_PRODUCTION_LOST:
			dal.meat_production_lost = Float.parseFloat(value.toString());
			break;
		case VC.MILK_PRODUCTION_LOST:
			dal.milk_production_lost = Float.parseFloat(value.toString());
			break;
		case VC.OTHER_PRODUCTS_LOST:
			dal.other_products_lost = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dal;
	}

	static Object getValue(DALLivestock dal, String field) {
		Object o = null;
		switch (field) {
		case VC.ANIMALS_KILLED:
			o = dal.animal_killed;
			break;
		case VC.AVERAGE_WEIGHT_DEAD:
			o = dal.average_weight_dead;
			break;
		case VC.LCU_ANIMALS_KILLED:
			o = dal.lcu_animals_killed;
			break;
		case VC.STORED_MEAT_DSTR:
			o = dal.stored_meat_dstr;
			break;
		case VC.STORED_MILK_DSTR:
			o = dal.stored_milk_dstr;
			break;
		case VC.OTHER_PRODUCTS_DSTR:
			o = dal.other_products_dstr;
			break;
		case VC.ANIMALS_INJURED:
			o = dal.animals_injured;
			break;
		case VC.MEAT_PRODUCTION_LOST:
			o = dal.meat_production_lost;
			break;
		case VC.MILK_PRODUCTION_LOST:
			o = dal.milk_production_lost;
			break;
		case VC.OTHER_PRODUCTS_LOST:
			o = dal.other_products_lost;
			break;
		default:
			break;
		}
		return o;
	}

	public void setValues(DbDataObject subsectorDAL, DbDataObject newDALSubsector) {
		subsectorDAL.setVal(VC.ANIMALS_KILLED, newDALSubsector.getVal(VC.ANIMALS_KILLED));
		subsectorDAL.setVal(VC.AVERAGE_WEIGHT_DEAD, newDALSubsector.getVal(VC.AVERAGE_WEIGHT_DEAD));
		subsectorDAL.setVal(VC.LCU_ANIMALS_KILLED, newDALSubsector.getVal(VC.LCU_ANIMALS_KILLED));
		subsectorDAL.setVal(VC.STORED_MEAT_DSTR, newDALSubsector.getVal(VC.STORED_MEAT_DSTR));
		subsectorDAL.setVal(VC.STORED_MILK_DSTR, newDALSubsector.getVal(VC.STORED_MILK_DSTR));
		subsectorDAL.setVal(VC.OTHER_PRODUCTS_DSTR, newDALSubsector.getVal(VC.OTHER_PRODUCTS_DSTR));
		subsectorDAL.setVal(VC.ANIMALS_INJURED, newDALSubsector.getVal(VC.ANIMALS_INJURED));
		subsectorDAL.setVal(VC.MEAT_PRODUCTION_LOST, newDALSubsector.getVal(VC.MEAT_PRODUCTION_LOST));
		subsectorDAL.setVal(VC.MILK_PRODUCTION_LOST, newDALSubsector.getVal(VC.MILK_PRODUCTION_LOST));
		subsectorDAL.setVal(VC.OTHER_PRODUCTS_LOST, newDALSubsector.getVal(VC.OTHER_PRODUCTS_LOST));
	}

	public void setAllValuesToZero(DbDataObject subsectorDAL) {
		subsectorDAL.setVal(VC.ANIMALS_KILLED, new BigDecimal(0L));
		subsectorDAL.setVal(VC.AVERAGE_WEIGHT_DEAD, new BigDecimal(0L));
		subsectorDAL.setVal(VC.LCU_ANIMALS_KILLED, new BigDecimal(0L));
		subsectorDAL.setVal(VC.STORED_MEAT_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.STORED_MILK_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.OTHER_PRODUCTS_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.ANIMALS_INJURED, new BigDecimal(0L));
		subsectorDAL.setVal(VC.MEAT_PRODUCTION_LOST, new BigDecimal(0L));
		subsectorDAL.setVal(VC.MILK_PRODUCTION_LOST, new BigDecimal(0L));
		subsectorDAL.setVal(VC.OTHER_PRODUCTS_LOST, new BigDecimal(0L));
	}

}