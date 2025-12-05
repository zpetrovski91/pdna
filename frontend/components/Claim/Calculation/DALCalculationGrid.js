import { React, PropTypes, elements, connect } from 'perun-core'
const { useState } = React
import useMount from '../../../helpers/hooks/useMount'
const { alertUser } = elements
import { getMainLabel } from '../../../helpers/labels'
import { strcmp, isValidArray } from '../../../helpers/utils'
import icons from '../../../svg/icons'
import DALCalculationTable from './DALCalculationTable'

const DALCalculationGrid = props => {
  const { calculations, assetClaims, handleSideMenuClick, valuateDAL, valuateDALPrompt, claimStatus, userGroups, context } = props
  const [emptyGridMessage, setEmptyGridMessage] = useState(false)

  useMount(() => checkIfShouldCalculate())

  const checkIfShouldCalculate = () => {
    if (strcmp(claimStatus, 'draft') && !userGroups?.includes('REGISTRATORS')) {
      if (!isValidArray(calculations, 1) && !isValidArray(assetClaims, 1)) {
        alertUser(true, 'info', getMainLabel('no_asset_claims', context),
          getMainLabel('no_asset_claims_prompt', context) + '?',
          () => handleSideMenuClick('assetClaim', 'asset_claim', '', ''),
          () => setEmptyGridMessage(true), true, getMainLabel('yes', context), getMainLabel('no', context)
        )
      } else if (!isValidArray(calculations, 1) && assetClaims) {
        alertUser(true, 'info', getMainLabel('no_calculation', context),
          getMainLabel('no_calculation_prompt', context) + '?',
          () => valuateDAL(assetClaims), () => setEmptyGridMessage(true), true,
          getMainLabel('yes', context), getMainLabel('no', context)
        )
      }
    } else {
      if ((!isValidArray(calculations, 1) && !assetClaims) || (!isValidArray(calculations, 1) && assetClaims)) {
        setEmptyGridMessage(true)
      }
    }
  }

  return <div {...isValidArray(calculations, 1) && { className: 'calc-calculationGridHolder' }}>
    {isValidArray(calculations, 1) && <div className='calc-buttons-container'>
      {!userGroups?.includes('REGISTRATORS') && <button className='btn calc-button' onClick={() => valuateDALPrompt(assetClaims)}
      >{icons.recalculate}{getMainLabel('click_here_to_recalculate', context)}
      </button>}
    </div>}
    <div className='container' style={{ height: '82.5%', overflow: 'auto' }}>
      {emptyGridMessage && <h1 style={{ textAlign: 'center', fontWeight: 'bold', marginTop: '0.5rem' }}>
        {getMainLabel('no_dal_calculation', context)}
      </h1>}
      {isValidArray(calculations, 1) && <DALCalculationTable calculations={calculations} context={context} />}
    </div>
  </div>
}

DALCalculationGrid.propTypes = {
  calculations: PropTypes.array,
  assetClaims: PropTypes.array,
  userGroups: PropTypes.array,
  handleSideMenuClick: PropTypes.func,
  valuateDALPrompt: PropTypes.func,
  valuateDAL: PropTypes.func,
  claimStatus: PropTypes.string,
  context: PropTypes.object,
}

const mapStateToProps = state => ({
  calculations: state.calculations.dalCalculations
})

export default connect(mapStateToProps)(DALCalculationGrid)
