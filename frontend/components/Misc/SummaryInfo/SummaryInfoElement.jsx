import { React, PropTypes } from 'perun-core'
import { getTableLabel } from '../../../helpers/labels'

const SummaryInfoElement = ({ tableName, value, labelCode, className }, context) => {
  const label = getTableLabel(tableName, labelCode, context)
  return <>
    <p style={{ marginTop: '1px', marginBottom: '0' }}>
      {label}&#58; <span title={`${label}: ${value}`} className={className}>{value}</span>
    </p>
  </>
}

SummaryInfoElement.contextTypes = {
  intl: PropTypes.object.isRequired
}

SummaryInfoElement.propTypes = {
  tableName: PropTypes.string.isRequired,
  value: PropTypes.string.isRequired,
  labelCode: PropTypes.string.isRequired,
  className: PropTypes.string
}

export default SummaryInfoElement
