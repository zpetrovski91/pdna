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
public class DALAquaculture {

	static final Logger log4j = LogManager.getLogger(DALAquaculture.class.getName());
	public float sd_fish_and_products;
	public float lpf_lb_ponds;
	public float lpf_lb_pend_tanks;
	public float lpf_ws_cages_pend;

	public DALAquaculture() {
	}

	static DbDataObject setValues(DbDataObject obj, DALAquaculture dal) {
		obj.setVal(VC.SD_FISH_AND_PRODUCTS, dal.sd_fish_and_products);
		obj.setVal(VC.LPF_LB_PONDS, dal.lpf_lb_ponds);
		obj.setVal(VC.LPF_LB_PENS_TANKS, dal.lpf_lb_pend_tanks);
		obj.setVal(VC.LPF_WS_CAGES_PENS, dal.lpf_ws_cages_pend);
		return obj;
	}

	static DALAquaculture setValue(DALAquaculture dal, String field, Object value) {
		switch (field) {
		case VC.SD_FISH_AND_PRODUCTS:
			dal.sd_fish_and_products = Float.parseFloat(value.toString());
			break;
		case VC.LPF_LB_PONDS:
			dal.lpf_lb_ponds = Float.parseFloat(value.toString());
			break;
		case VC.LPF_LB_PENS_TANKS:
			dal.lpf_lb_pend_tanks = Float.parseFloat(value.toString());
			break;
		case VC.LPF_WS_CAGES_PENS:
			dal.lpf_ws_cages_pend = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dal;
	}

	static Object getValue(DALAquaculture dal, String field) {
		Object o = null;
		switch (field) {
		case VC.SD_FISH_AND_PRODUCTS:
			o = dal.sd_fish_and_products;
			break;
		case VC.LPF_LB_PONDS:
			o = dal.lpf_lb_ponds;
			break;
		case VC.LPF_LB_PENS_TANKS:
			o = dal.lpf_lb_pend_tanks;
			break;
		case VC.LPF_WS_CAGES_PENS:
			o = dal.lpf_ws_cages_pend;
			break;
		default:
			break;
		}
		return o;
	}

	public void setValues(DbDataObject subsectorDAL, DbDataObject newDALSubsector) {
		subsectorDAL.setVal(VC.SD_FISH_AND_PRODUCTS, newDALSubsector.getVal(VC.SD_FISH_AND_PRODUCTS));
		subsectorDAL.setVal(VC.LPF_LB_PONDS, newDALSubsector.getVal(VC.LPF_LB_PONDS));
		subsectorDAL.setVal(VC.LPF_LB_PENS_TANKS, newDALSubsector.getVal(VC.LPF_LB_PENS_TANKS));
		subsectorDAL.setVal(VC.LPF_WS_CAGES_PENS, newDALSubsector.getVal(VC.LPF_WS_CAGES_PENS));
	}

	public void setAllValuesToZero(DbDataObject subsectorDAL) {
		subsectorDAL.setVal(VC.SD_FISH_AND_PRODUCTS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.LPF_LB_PONDS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.LPF_LB_PENS_TANKS, new BigDecimal(0L));
		subsectorDAL.setVal(VC.LPF_WS_CAGES_PENS, new BigDecimal(0L));
	}

}