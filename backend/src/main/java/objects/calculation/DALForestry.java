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
public class DALForestry {

	static final Logger log4j = LogManager.getLogger(DALForestry.class.getName());
	public float stored_wood_dstr;
	public float other_products_dstr;
	public float mashinery_damage;
	public float replacement_price;
	public float area_dstr;
	public float age_of_timber_stand;
	public float timber_volume;
	public float production_loss;

	public DALForestry() {
	}

	static DbDataObject setValues(DbDataObject obj, DALForestry dal) {
		obj.setVal(VC.STORED_WOOD_DSTR, dal.stored_wood_dstr);
		obj.setVal(VC.OTHER_PRODUCTS_DSTR, dal.other_products_dstr);
		obj.setVal(VC.MASHINERY_DAMAGE, dal.mashinery_damage);
		obj.setVal(VC.REPLACEMENT_PRICE, dal.replacement_price);
		obj.setVal(VC.AREA_DSTR, dal.area_dstr);
		/*obj.setVal(VC.AGE_OF_TIMBER_STAND, dal.age_of_timber_stand);
		obj.setVal(VC.TIMBER_VOLUME, dal.timber_volume);*/
		obj.setVal(VC.PRODUCTION_LOSS, dal.production_loss);
		return obj;
	}

	static DALForestry setValue(DALForestry dal, String field, Object value) {
		switch (field) {
		case VC.STORED_WOOD_DSTR:
			dal.stored_wood_dstr = Float.parseFloat(value.toString());
			break;
		case VC.OTHER_PRODUCTS_DSTR:
			dal.other_products_dstr = Float.parseFloat(value.toString());
			break;
		case VC.MASHINERY_DAMAGE:
			dal.mashinery_damage = Float.parseFloat(value.toString());
			break;
		case VC.REPLACEMENT_PRICE:
			dal.replacement_price = Float.parseFloat(value.toString());
			break;
		case VC.AREA_DSTR:
			dal.area_dstr = Float.parseFloat(value.toString());
			break;
		/*case VC.AGE_OF_TIMBER_STAND:
			dal.age_of_timber_stand = Float.parseFloat(value.toString());
			break;
		case VC.TIMBER_VOLUME:
			dal.timber_volume = Float.parseFloat(value.toString());
			break;*/
		case VC.PRODUCTION_LOSS:
			dal.production_loss = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dal;
	}

	static Object getValue(DALForestry dal, String field) {
		Object o = null;
		switch (field) {
		case VC.STORED_WOOD_DSTR:
			o = dal.stored_wood_dstr;
			break;
		case VC.OTHER_PRODUCTS_DSTR:
			o = dal.other_products_dstr;
			break;
		case VC.MASHINERY_DAMAGE:
			o = dal.mashinery_damage;
			break;
		case VC.REPLACEMENT_PRICE:
			o = dal.replacement_price;
			break;
		case VC.AREA_DSTR:
			o = dal.area_dstr;
			break;
		/*case VC.AGE_OF_TIMBER_STAND:
			o = dal.age_of_timber_stand;
			break;
		case VC.TIMBER_VOLUME:
			o = dal.timber_volume;
			break;*/
		case VC.PRODUCTION_LOSS:
			o = dal.production_loss;
			break;
		default:
			break;
		}
		return o;
	}

	public void setValues(DbDataObject subsectorDAL, DbDataObject newDALSubsector) {
		subsectorDAL.setVal(VC.STORED_WOOD_DSTR, newDALSubsector.getVal(VC.STORED_WOOD_DSTR));
		subsectorDAL.setVal(VC.OTHER_PRODUCTS_DSTR, newDALSubsector.getVal(VC.OTHER_PRODUCTS_DSTR));
		subsectorDAL.setVal(VC.MASHINERY_DAMAGE, newDALSubsector.getVal(VC.MASHINERY_DAMAGE));
		subsectorDAL.setVal(VC.REPLACEMENT_PRICE, newDALSubsector.getVal(VC.REPLACEMENT_PRICE));
		subsectorDAL.setVal(VC.AREA_DSTR, newDALSubsector.getVal(VC.AREA_DSTR));
		/*subsectorDAL.setVal(VC.AGE_OF_TIMBER_STAND, newDALSubsector.getVal(VC.AGE_OF_TIMBER_STAND));
		subsectorDAL.setVal(VC.TIMBER_VOLUME, newDALSubsector.getVal(VC.TIMBER_VOLUME));*/
		subsectorDAL.setVal(VC.PRODUCTION_LOSS, newDALSubsector.getVal(VC.PRODUCTION_LOSS));
	}

	public void setAllValuesToZero(DbDataObject subsectorDAL) {
		subsectorDAL.setVal(VC.STORED_WOOD_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.OTHER_PRODUCTS_DSTR, new BigDecimal(0L));
		subsectorDAL.setVal(VC.MASHINERY_DAMAGE, new BigDecimal(0L));
		subsectorDAL.setVal(VC.REPLACEMENT_PRICE, new BigDecimal(0L));
		subsectorDAL.setVal(VC.AREA_DSTR, new BigDecimal(0L));
		/*subsectorDAL.setVal(VC.AGE_OF_TIMBER_STAND, new BigDecimal(0L));
		subsectorDAL.setVal(VC.TIMBER_VOLUME, new BigDecimal(0L));*/
		subsectorDAL.setVal(VC.PRODUCTION_LOSS, new BigDecimal(0L));
	}

}