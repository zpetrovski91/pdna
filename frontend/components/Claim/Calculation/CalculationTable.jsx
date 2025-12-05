import { React, PropTypes, connect, elements, axios } from 'perun-core'
const { ReactBootstrap, alertUser } = elements
const { Table } = ReactBootstrap
import { DamagePopover, LossPopover } from './Popovers'
import { strcmp } from '../../../helpers/utils'
import { getMainLabel, getTableLabel } from '../../../helpers/labels'
import { formatCurrency } from './utils'
import { calculationHeadingLabels, tableName } from './config'

const { useEffect, useState } = React
const CalculationTable = ({ calculations, locale, currency, context, svSession, objectId, selectedGridRows }) => {
  useEffect(() => {
    getPopover()
  }, [])

  const [formula, setFormula] = useState(undefined)

  const getPopover = () => {
    let url = `${window.server}/WsPdna/getFormulasForDisasterClaim/${svSession}/${objectId}`
    axios.get(url).then(res => {
      if (res?.data?.data) {
        if (res.data.data?.length > 0) {
          const assetClaimObjId = selectedGridRows[0]?.['ASSET_CLAIM.OBJECT_ID'];
          if (assetClaimObjId) {
            const matchingCalculation = res.data.data.find(calculation => calculation.ASSET_CLAIM_ID === assetClaimObjId);
            setFormula(matchingCalculation ? [matchingCalculation] : '');
          }
          else {
            setFormula(res.data.data)
          }
        }
      }
    }).catch(err => {
      console.error(err)
      this.setState({ loading: false })
      const title = err.response?.data?.title || err
      const msg = err.response?.data?.message || ''
      alertUser(true, 'error', title, msg)
    })
  }

  const generateTableHeadings = () => {
    return calculationHeadingLabels.map(label => <th key={label} className='calc-cell-heading'>{getTableLabel(tableName, label, context)}</th>)
  }

  const generateTableRows = (calculation, index) => {
    const isTotal = strcmp(calculation?.['PROPERTY_NAME'], 'TOTAL CALCULATED')
    const cellClassName = isTotal ? '' : 'cursor-pointer'
    const cellStyle = isTotal ? { pointerEvents: 'none' } : {}
    return <tr key={index + 1}>
      {calculation?.['DAMAGE'] ?
        <DamagePopover context={context} calculation={calculation} damage={formula?.[index]?.['DAMAGE']} >
          <td key={`DAMAGE_COST_${calculation['DAMAGE']}_${index}`} className={cellClassName.trim()} style={cellStyle}>
            {formatCurrency(locale, currency, calculation['DAMAGE'])}
          </td>
        </DamagePopover>
        : <td key='DAMAGE_COST_NOT_FOUND'>N/A</td>
      }
      {calculation?.['LOSS'] ?
        <LossPopover context={context} calculation={calculation} loss={formula?.[index]?.['LOSS']}>
          <td key={`DAMAGE_COST_${calculation['LOSS']}_${index}`} className={cellClassName.trim()} style={cellStyle}>
            {formatCurrency(locale, currency, calculation['LOSS'])}
          </td>
        </LossPopover>
        : <td key='LOSS_COST_NOT_FOUND'>N/A</td>
      }
      {calculation?.['TOTAL_COST'] ?
        <td key={`TOTAL_COST_${calculation['TOTAL_COST']}_${index}`} style={cellStyle}>
          {formatCurrency(locale, currency, calculation['TOTAL_COST'])}
        </td>
        : <td key='TOTAL_COST_NOT_FOUND'>N/A</td>
      }
    </tr>
  }

  const generateTable = () => {
    return calculations && calculations.map((calculation, index) => (
      <div key={index} id={`calculation-container-${index + 1}`} className='border border-dark rounded mb-4'>
        {!strcmp(calculation?.['PROPERTY_NAME'], 'TOTAL CALCULATED') && <>
          <div className='calc-property-name-container'>
            <p className='calc-property-name-paragraph' style={{ fontWeight: '200' }}>
              {getTableLabel('asset_claim', 'property_name', context)}
            </p>
            <span className='calc-property-name-colon'>&#58;</span>
            <h2 className='calc-property-name-heading'>{calculation?.['PROPERTY_NAME'] || ''}</h2>
          </div>
          <div className='container'>
            <div className='row'>
              {calculation?.['COMMODITY_OR_ASSET'] ? <div className='col-md-6'>
                <div className='d-flex flex-column align-items-center justify-content-center text-center'>
                  <h4>
                    {getTableLabel('asset_claim', 'commodity_or_asset', context)}
                    <br />
                    <small className='text-muted text-break'>{calculation?.['COMMODITY_OR_ASSET'] || ''}</small>
                  </h4>
                </div>
              </div> : <div className='col-md-6'>
                <h4 className='text-center font-weight-bold'>{getMainLabel('no_asset_or_commodity_info_found', context)}</h4>
              </div>}
              {calculation?.['LOCATION'] ? <div className='col-md-6'>
                <div className='d-flex flex-column align-items-center justify-content-center text-center'>
                  <h4>
                    {getTableLabel('asset_claim', 'location', context)}
                    <br />
                    <small className='text-muted text-break'>{calculation?.['LOCATION'] || ''}</small>
                  </h4>
                </div>
              </div> : <div className='col-md-6'>
                <h4 className='text-center font-weight-bold'>{getMainLabel('no_location_info_found', context)}</h4>
              </div>}
            </div>
          </div>
        </>}
        {strcmp(calculation?.['PROPERTY_NAME'], 'TOTAL CALCULATED') &&
          <h1 className='calc-total-calculation-heading'>{getMainLabel('total_calculation', context)}</h1>
        }
        <Table key={index + 1} id={`calculation-table-${index + 1}`} className='table calc-table-secondary mb-0'>
          <thead><tr>{generateTableHeadings()}</tr></thead>
          <tbody>{generateTableRows(calculation, index)}</tbody>
        </Table>
      </div>
    ))
  }

  return <>
    {formula && generateTable()}
  </>
}

CalculationTable.propTypes = {
  calculations: PropTypes.array,
  locale: PropTypes.string,
  currency: PropTypes.string,
  context: PropTypes.object,
}

const mapStateToProps = state => ({
  svSession: state.security.svSession,
  locale: state.intl.locale,
  currency: state.currency.currentCurrency,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
})

export default connect(mapStateToProps)(CalculationTable)
