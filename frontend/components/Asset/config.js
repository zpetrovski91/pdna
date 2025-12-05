export const tableName = 'ASSET_TYPE'
export const categoriesToWatch = ['32', '22']
export const fieldsToDisable = [
  { section: 'asset_type.basic_info', key: 'STD_INCOME_PER_UNIT' },
  { section: 'asset_type.evaluation_fields', key: 'STANDARD_RECOVERY' },
];
export const subsectorsToWatch = ['2', '3']

// A helper function for getting the subsector names & values
export function getSubsectors() {
  return {
    subsectors: ['aquaculture', 'crop', 'forestry', 'livestock', 'items'],
    subsectorValues: ['3', '1', '5', '2', '6'],
  }
}