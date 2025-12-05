import { React, PropTypes, Loading, elements, createHashHistory, connect, axios } from 'perun-core'
const { useState, useEffect } = React
const hashHistory = createHashHistory()
const { alertUser } = elements
import CalculationTable from './CalculationTable'
import { strcmp, isValidArray } from '../../../helpers/utils'
import { handleErrorResponse } from '../../../helpers/handleErrorResponse'
import { logOutAfterInvalidSession } from '../../../helpers/handleErrorResponse'
import { getMainLabel } from '../../../helpers/labels'
import icons from '../../../svg/icons'

const CalculationGrid = (props, context) => {
  const {
    loading, calculations, handleSideMenuClick, valuateAssetClaim, valuateAssetClaimPrompt,
    claimStatus, userGroups, printReport, selectedGridRows, assetClaimsScreen
  } = props

  const [emptyGridMessage, setEmptyGridMessage] = useState(false)
  const [assetClaimsS, setAssetClaimsS] = useState([])
  const [calculationsArray, setCalculationsArray] = useState(calculations);
  useEffect(() => {
    getAssetClaimsPerDisasterClaim()
  }, [])

  useEffect(() => {
    const assetClaimObjId = selectedGridRows[0]?.['ASSET_CLAIM.OBJECT_ID'];
    if (assetClaimObjId) {
      const matchingCalculation = calculations.find(calculation => calculation.ASSET_CLAIM_ID === assetClaimObjId);
      setCalculationsArray(matchingCalculation ? [matchingCalculation] : '');
    } else {
      setCalculationsArray(calculations);
    }
    if (!calculationsArray) {
      setEmptyGridMessage(false);
    }
  }, [selectedGridRows, calculations]);

  const getAssetClaimsPerDisasterClaim = () => {
    const { session, objectId } = props
    const verbPath = `WsPdna/getAssetClaimsByDisasterClaim/${session}/${objectId}/ASSET_CLAIM/100/PKID`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data.data) {
        if (res.data.data.type && strcmp(res.data.data.type, 'error')) {
          if (strcmp(res.data.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data.data, res.data.data.title, session, hashHistory, context)
          } else {
            handleErrorResponse(res.data.data, context)
          }
        } else {
          if (isValidArray(res.data.data, 1)) {
            let assetClaims = []
            res.data.data.forEach(assetClaim => {
              assetClaims.push(assetClaim['ASSET_CLAIM.OBJECT_ID'])
            })
            setAssetClaimsS(assetClaims)
            checkIfShouldCalculate(assetClaims)
          } else {
            checkIfShouldCalculate([])
          }
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })

  }
  const checkIfShouldCalculate = (assetClaims) => {
    if (strcmp(claimStatus, 'draft') && !userGroups?.includes('REGISTRATORS')) {
      if (!isValidArray(calculationsArray, 1) && !isValidArray(assetClaims, 1)) {
        alertUser(true, 'info', getMainLabel('no_asset_claims', context),
          getMainLabel('no_asset_claims_prompt', context) + '?',
          () => handleSideMenuClick('assetClaim', 'asset_claim', '', ''),
          () => setEmptyGridMessage(true), true, getMainLabel('yes', context), getMainLabel('no', context)
        );
      } else if (!isValidArray(calculationsArray, 1) && assetClaims) {
        if (!assetClaimsScreen) {
          alertUser(true, 'info', getMainLabel('no_calculation', context),
            getMainLabel('no_calculation_prompt', context) + '?',
            () => valuateAssetClaim(assetClaims), () => setEmptyGridMessage(true), true,
            getMainLabel('yes', context), getMainLabel('no', context)
          );
        } else {
          setEmptyGridMessage(true);
        }
      }
    } else {
      if ((!isValidArray(calculationsArray, 1) && !assetClaims) || (!isValidArray(calculationsArray, 1) && assetClaims)) {
        setEmptyGridMessage(true);
      }
    }
  }

  return <div {...isValidArray(calculationsArray, 1) && { className: 'calc-calculationGridHolder' }}>
    {loading && <Loading />}
    {isValidArray(calculationsArray, 1) && <div className='calc-buttons-container'>
      <button className='btn calc-button calc-print' style={{ marginRight: '0.5rem' }} onClick={() => printReport('claim_assets_calc')}
      >{icons.print}{getMainLabel('print', context)}
      </button>
      {!userGroups?.includes('REGISTRATORS') && <button className='btn calc-button' onClick={() => valuateAssetClaimPrompt(assetClaimsS)}
      >{icons.recalculate}{getMainLabel('click_here_to_recalculate', context)}
      </button>}
    </div>}
    {calculationsArray === '' && (
      <div className='calc-empty-calculations-container'>
        <button className='btn calc-button calc-recalculate' onClick={() => valuateAssetClaimPrompt(assetClaimsS)}>
          {icons.recalculate}{getMainLabel('click_here_to_recalculate', context)}
        </button>
      </div>
    )}
    <div className='calc-container' style={{ height: '77vh', overflow: 'auto' }}>
      {emptyGridMessage && <h1 style={{ textAlign: 'center', fontWeight: 'bold', marginTop: '0.5rem' }}>
        {getMainLabel('no_calculation', context)}
      </h1>}
      {isValidArray(calculationsArray, 1) && <CalculationTable objectId={props.objectId} calculations={calculationsArray} context={context} />}
    </div>
  </div>
}

CalculationGrid.propTypes = {
  calculations: PropTypes.array,
  loading: PropTypes.bool,
  assetClaims: PropTypes.array,
  userGroups: PropTypes.array,
  handleSideMenuClick: PropTypes.func,
  valuateAssetClaimPrompt: PropTypes.func,
  valuateAssetClaim: PropTypes.func,
  printReport: PropTypes.func,
  claimStatus: PropTypes.string,
  context: PropTypes.object,

}
CalculationGrid.contextTypes = {
  intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  calculations: state.calculations.calculations,
  loading: state.calculations.loading,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
})

export default connect(mapStateToProps)(CalculationGrid)