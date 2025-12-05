import { React, PropTypes } from 'perun-core'
import SummaryInfoElement from './SummaryInfoElement'
import { getClaimTargetLabel } from '../../Claim/utils'
import { strcmp } from '../../../helpers/utils'
import { getTableLabel } from '../../../helpers/labels'

const generateSummaryInfo = (data, tableName, context, entity) => {
  let summaryInfo
  let className = 'summaryInfoParagraph'

  switch (tableName) {
    case 'disaster':
      const { disasterName, disasterType } = data
      summaryInfo = <>
        <SummaryInfoElement tableName={tableName} value={disasterName} labelCode='name' className={className} />
        <SummaryInfoElement tableName={tableName} value={disasterType} labelCode='type' className={className} />
      </>
      break;
    case 'asset_type':
      const { assetName } = data
      summaryInfo = <>
        <SummaryInfoElement tableName={tableName} value={decodeURIComponent(assetName)} labelCode='asset' className={className} />
      </>
      break;
    case 'disaster_claim':
      const { status, disasterClaimId, target, location, name, date } = data
      let translatedStatus
      if (strcmp(status, 'final')) {
        className = className += `summaryInfoStatus-side`
        translatedStatus = getTableLabel('disaster_claim', 'final', context)
      } else {
        className = className += `summaryInfoSecondary-side`
        translatedStatus = getTableLabel('disaster_claim', 'draft', context)
      }
      const claimTarget = getClaimTargetLabel(target, 'disaster_claim', context)
      summaryInfo = <>
        <SummaryInfoElement tableName={tableName} value={translatedStatus} labelCode='claim_status' className={className} />
        <SummaryInfoElement tableName={tableName} value={disasterClaimId} labelCode='disaster_claim_id' className={className} />
        <SummaryInfoElement tableName={tableName} value={claimTarget} labelCode='target' className={className} />
        <SummaryInfoElement tableName={tableName} value={location} labelCode='location' className={className} />
        <SummaryInfoElement tableName={tableName} value={name} labelCode='disaster_name' className={className} />
        <SummaryInfoElement tableName={tableName} value={date} labelCode='dt_received' className={className} />
        {entity && <>
          <SummaryInfoElement tableName={tableName} value={entity?.[0]?.['ENTITY.ENTITY_NAME'] || ''} labelCode='entity_name' className={className} />
          <SummaryInfoElement tableName={tableName} value={entity?.[0]?.['ENTITY.IDENTITY_CODE' || '']} labelCode='entity_identity_code' className={className} />
          <SummaryInfoElement tableName={tableName} value={entity?.[0]?.['ENTITY.LOCATION' || '']} labelCode='entity_location' className={className} />
        </>}
      </>
      break;
    case 'asset_claim':
      const { propertyName } = data
      summaryInfo = <>
        <SummaryInfoElement tableName={tableName} value={propertyName} labelCode='property_name' className={className} />
      </>
      break;
    default:
      break;
  }
  return summaryInfo
}

const SummaryInfo = ({ data, tableName, entity }, context) => {
  return <div id={`${tableName}-summary-info-row`} className={'summary-info-row-side'}>
    <div className={'summary-info-details-side'}>
      {generateSummaryInfo(data, tableName, context, entity)}
    </div>
  </div>
}

SummaryInfo.contextTypes = {
  intl: PropTypes.object.isRequired
}

SummaryInfo.propTypes = {
  data: PropTypes.object.isRequired,
  tableName: PropTypes.string.isRequired
}

export default SummaryInfo
