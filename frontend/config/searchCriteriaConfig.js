export function getSearchCriteriaByTableName (tableName) {
  const criteria = {
    ASSET_TYPE: [
      { value: 'NAME', label: 'name' }
    ],
    DISASTER: [
      { value: 'NAME', label: 'name' }
    ],
    DISASTER_TYPE: [
      { value: 'MAIN_CLASSIFICATION', label: 'main_classification' },
      { value: 'SPECIFIC_DISASTER', label: 'specific_disaster' }
    ],
    DISASTER_CLAIM: [
      { value: 'DISASTER_CLAIM_ID', label: 'disaster_claim_id' },
      { value: 'STATUS', label: 'status' },
      { value: 'DISASTER_ID', label: 'disaster_name' }
    ],
    ENTITY: [
      { value: 'NAME', label: 'name' },
      { value: 'IDENTITY_CODE', label: 'identity_code' },
      { value: 'MOBILE', label: 'mobile_number' },
      { value: 'PHONE', label: 'phone_number' }
    ],
    VILLAGE: [
      { value: 'REGION', label: 'search_by_region' },
      { value: 'MUNICIPALITY', label: 'search_by_municipality' },
      { value: 'COMMUNITY', label: 'search_by_community' }
    ]
  }

  return criteria[tableName]
}
