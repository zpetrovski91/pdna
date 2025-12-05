import { React, PropTypes, connect } from 'perun-core'
const { Fragment } = React
import { formatCurrency } from '../Calculation/utils'
import CONSTANTS from '../../../helpers/constants/constants'
const { CLAIM_CALCULATION } = CONSTANTS
import { getMainLabel, getTableLabel } from '../../../helpers/labels'


const CalculationDetails = ({ calculation, locale, currency, context }) => {
  return <Fragment>
    <div className='row'>
      <div className='col-md-12'><h5 className={`titleCalcDetails-main`}>{getMainLabel('calculation_details', context)}</h5></div>
    </div>
    <div className='row'>
      <div className={`claimCalcHolder-main p-2 col-md-12`} >
        <span id='claim-calculation-damage'>
          {getTableLabel(CLAIM_CALCULATION.toLowerCase(), 'damage', context)}&#58;
          <strong className='ml-1 mr-1'>{formatCurrency(locale, currency, calculation?.DAMAGE)}</strong>
        </span>
        <span id='claim-calculation-loss'>
          {getTableLabel(CLAIM_CALCULATION.toLowerCase(), 'loss', context)}&#58;
          <strong className='ml-1 mr-1'>{formatCurrency(locale, currency, calculation?.LOSS)}</strong>
        </span>
        <span id='claim-calculation-total-cost'>
          {getTableLabel(CLAIM_CALCULATION.toLowerCase(), 'total_cost', context)}&#58;
          <strong className='ml-1 mr-1'>{formatCurrency(locale, currency, calculation?.TOTAL_COST)}</strong>
        </span>
      </div>
    </div>
  </Fragment>
}

CalculationDetails.propTypes = {
  calculation: PropTypes.array.isRequired,
  context: PropTypes.object.isRequired,
  locale: PropTypes.string.isRequired,
  currency: PropTypes.string.isRequired
}

const mapStateToProps = state => ({
  locale: state.intl.locale,
  currency: state.currency.currentCurrency
})

export default connect(mapStateToProps)(CalculationDetails)
