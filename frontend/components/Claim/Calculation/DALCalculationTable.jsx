import { React, PropTypes, connect } from 'perun-core'
import { getTableLabel,getMainLabel} from '../../../helpers/labels'
import { formatCurrency } from './utils'
import { dalCalculationHeadingLabels, tableName } from './config'

const DALCalculationTable = ({ calculations, locale, currency, context }) => {
  const generateTableHeadings = () => {
    return dalCalculationHeadingLabels.map(label => <th key={label} className='calc-cell-heading'>{getTableLabel(tableName, label, context)}</th>)
  }

  const generateTableRows = (calculation, index) => {
    return (
      <tr key={index + 1}>
        {(calculation['TOTAL_DAMAGE'] || calculation['TOTAL_DAMAGE_ALL'])
          ? <td key={`TOTAL_DAMAGE_${calculation['TOTAL_DAMAGE'] || calculation['TOTAL_DAMAGE_ALL']}_${index}`} className='w-50'>
            {formatCurrency(locale, currency, calculation['TOTAL_DAMAGE'] || calculation['TOTAL_DAMAGE_ALL'])}
          </td>
          : <td key='LCU_TOTAL_DAMAGE_NOT_FOUND' className='w-50'>N/A</td>
        }
        {(calculation['TOTAL_LOSS'] || calculation['TOTAL_LOSS_ALL'])
          ? <td key={`TOTAL_LOSS_${calculation['TOTAL_LOSS'] || calculation['TOTAL_LOSS_ALL']}_${index}`} className='w-50'>
            {formatCurrency(locale, currency, calculation['TOTAL_LOSS'] || calculation['TOTAL_LOSS_ALL'])}
          </td>
          : <td key='LCU_TOTAL_LOSS_NOT_FOUND' className='w-50'>N/A</td>
        }
      </tr>
    );
  }

  const generateTable = () => {
    return calculations && calculations.map((calculation, index) => (
      <div key={index} id={`dal-calculation-container-${index + 1}`}>
        {calculation['SUBSECTOR'] && <div className='calc-property-name-container'>
          <p className='calc-property-name-paragraph' style={{ fontWeight: '200' }}>
            {getTableLabel('asset_claim', 'region', context)}
          </p>
          <span className='calc-property-name-colon'>&#58;</span>
          <h2 className='calc-property-name-heading'>{calculation['SUBSECTOR']}</h2>
        </div>}

        {calculation?.['TOTAL_DAMAGE_ALL'] &&
        <h1 className='calc-total-calculation-heading'>{getMainLabel('total_calculation', context)}</h1>
        }
        <table key={index + 1} id={`calculation-table-${index + 1}`} className='table calc-table'>
          <thead><tr>{generateTableHeadings()}</tr></thead>
          <tbody>{generateTableRows(calculation, index)}</tbody>
        </table>
      </div>
    ))
  }

  return generateTable()
}

DALCalculationTable.propTypes = {
  calculations: PropTypes.array,
  locale: PropTypes.string,
  currency: PropTypes.string,
  context: PropTypes.object,
}

const mapStateToProps = state => ({
  locale: state.intl.locale,
  currency: state.currency.currentCurrency
})

export default connect(mapStateToProps)(DALCalculationTable)