import { React, PropTypes, connect } from 'perun-core'
import { formatCurrency } from '../Claim/Calculation/utils'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { isValidArray } from '../../helpers/utils'

class DisasterDetails extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      tableName: 'dal_calculation',
      secondaryTableName: 'asset_type',
      tertiaryTableName: 'claim_calculation',
      headingLabels: ['aquaculture', 'crop', 'forestry', 'livestock', 'total']
    }
  }

  generateTableHeadings = () => {
    const { headingLabels, secondaryTableName } = this.state
    return headingLabels.map(label => <th key={label} className='calc-cell-heading-secondary'>{getTableLabel(secondaryTableName, label, this.context)}</th>)
  }

  generateTableRows = (calculation, index) => {
    const { locale, currency } = this.props
    const { tertiaryTableName } = this.state
    return <tr key={index + 1}>
      {calculation['Aquaculture']
        ? <td className='calc-customCssTh' key={`${calculation['Aquaculture']}_${index}`}>
          <div className='d-flex flex-column flex-wrap justify-content-center'>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'damage', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Aquaculture']['Damage'])}</strong>
            </p>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'loss', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Aquaculture']['Loss'])}</strong>
            </p>
          </div>
        </td> : <td className='calc-customCssTh' key={`AQUACULTURE_INFO_NOT_FOUND_${index}`}>N/A</td>
      }
      {calculation['Crops']
        ? <td className='calc-customCssTh' key={`${calculation['Crops']}_${index}`}>
          <div className='d-flex flex-column flex-wrap justify-content-center'>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'damage', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Crops']['Damage'])}</strong>
            </p>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'loss', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Crops']['Loss'])}</strong>
            </p>
          </div>
        </td> : <td className='calc-customCssTh' key={`CROPS_INFO_NOT_FOUND_${index}`}>N/A</td>
      }
      {calculation['Forestry']
        ? <td className='calc-customCssTh' key={`${calculation['Forestry']}_${index}`}>
          <div className='d-flex flex-column flex-wrap justify-content-center'>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'damage', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Forestry']['Damage'])}</strong>
            </p>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'loss', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Forestry']['Loss'])}</strong>
            </p>
          </div>
        </td> : <td className='calc-customCssTh' key={`FORESTRY_INFO_NOT_FOUND_${index}`}>N/A</td>
      }
      {calculation['Livestock']
        ? <td className='calc-customCssTh' key={`${calculation['Livestock']}_${index}`}>
          <div className='d-flex flex-column flex-wrap justify-content-center'>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'damage', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Livestock']['Damage'])}</strong>
            </p>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'loss', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Livestock']['Loss'])}</strong>
            </p>
          </div>
        </td> : <td className='calc-customCssTh' key={`LIVESTOCK_INFO_NOT_FOUND_${index}`}>N/A</td>
      }
      {calculation['Total']
        ? <td className='calc-customCssTh' key={`${calculation['Total']}_${index}`}>
          <div className='d-flex flex-column flex-wrap justify-content-center'>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'damage', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Total']['Damage'])}</strong>
            </p>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'loss', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Total']['Loss'])}</strong>
            </p>
            <p className='mb-0'>
              <span className='mr-1'>{getTableLabel(tertiaryTableName, 'total_damage_loss', this.context)}&#58;</span>
              <strong>{formatCurrency(locale, currency, calculation['Total']['Total_damage_loss'])}</strong>
            </p>
          </div>
        </td> : <td className='calc-customCssTh' key={`TOTAL_INFO_NOT_FOUND_${index}`}>N/A</td>
      }
    </tr>
  }

  generateTable = dalsPerRegion => {
    return dalsPerRegion.map((calculation, index) => (
      <div key={index} id={`calculation-container-${index + 1}`} className='p-3 mb-n3 align="center' style={{ textAlign: '-webkit-center' }}>
        <div className='calc-property-name-container calc-titleStyle'>
          <p className='calc-property-name-paragraph' style={{ fontWeight: '200', fontSize: '20px' }}>
            {getMainLabel('region', this.context)}
          </p>
          <span className='calc-property-name-colon' style={{ fontSize: '20px' }}>&#58;</span>
          <h2 className='calc-property-name-heading' style={{ fontSize: '20px' }}>{calculation['REGION']}</h2>
        </div>
        <table key={index + 1} id={`calculation-table-${index + 1}`} style={{ borderBottom: 'none' }} className='table calc-table'>
          <thead><tr>{this.generateTableHeadings()}</tr></thead>
          <tbody className='calc-customTdTable'>{this.generateTableRows(calculation, index)}</tbody>
        </table>
      </div>
    ))
  }

  render() {
    const { dalsPerRegion } = this.props
    const maxHeight = isValidArray(dalsPerRegion, 2) ? '40%' : '100%'

    return <div className='dals-per-region-container' style={{ maxHeight }}>
      <div className='p-3'>{isValidArray(dalsPerRegion, 1) && this.generateTable(dalsPerRegion)}</div>
    </div>
  }
}

DisasterDetails.contextTypes = {
  intl: PropTypes.object.isRequired
}

DisasterDetails.propTypes = {
  session: PropTypes.string,
  dalsPerRegion: PropTypes.array,
  locale: PropTypes.string,
  currency: PropTypes.string
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  dalsPerRegion: state.dalPerRegion.dalsPerRegion,
  locale: state.intl.locale,
  currency: state.currency.currentCurrency
})

export default connect(mapStateToProps)(DisasterDetails)
