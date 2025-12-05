import { labelBasePath } from '../config/config'

export function getMainLabel (labelCode, context) {
  return context.intl.formatMessage({
    id: `${labelBasePath}.${labelCode}`,
    defaultMessage: `${labelBasePath}.${labelCode}`
  })
}

export function getTableLabel (tableName, labelCode, context) {
  return context.intl.formatMessage({
    id: `${labelBasePath}.${tableName}.${labelCode}`,
    defaultMessage: `${labelBasePath}.${tableName}.${labelCode}`
  })
}
