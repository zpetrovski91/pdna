import { redux } from 'perun-core'
const { store } = redux
import { kyrgyzstaniSom } from '../../../config/config'

/**
 * A function that formats a certain amount to a desired currency
 * @param {string} locale The locale which will be used
 * @param {string} currency The currency in which the amount will be displayed
 * @param {number} amount The amount that will be formatted
 */
export function formatCurrency(locale, currency, amount) {
  return new Intl.NumberFormat(locale, { style: 'currency', currency: currency || kyrgyzstaniSom, currencyDisplay: 'code' }).format(amount)
}

/**
 * A function that pairs the calculations with the appropriate asset type for their respective asset claim
 * @param {array} assetTypes The asset claim with its asset type data
 * @param {array} calculations The calculations that will be paired & extended with additional data
 */
export function pairCalculationsWithAssetTypes(assetTypes, calculations) {
  store.dispatch({ type: 'PAIRING_AND_EXTENDING_THE_CALCULATIONS' })
  const calculationsArr = calculations.slice()
  const assetTypesArr = assetTypes.slice()
  const totalCalculation = calculationsArr.filter(calculation => !calculation.ASSET_CLAIM_ID)[0]
  let extendedCalculations = []
  calculationsArr.forEach(calculation => {
    if (calculation.ASSET_CLAIM_ID) {
      const calculationObj = calculation
      const assetType = assetTypesArr.filter(assetType => assetType.assetClaimId === calculation.ASSET_CLAIM_ID)[0]
      Reflect.set(calculationObj, 'assetType', assetType)
      extendedCalculations.push(calculationObj)

      if (extendedCalculations.length === calculationsArr.length - 1) {
        extendedCalculations.push(totalCalculation)
        store.dispatch({ type: 'FINISHED_PAIRING_AND_EXTENDING_THE_CALCULATIONS' })
        store.dispatch({ type: 'GOT_THE_EXTENDED_BASIC_CALCULATIONS', payload: extendedCalculations })
      }
    }
  })
}

/**
 * A function for getting the calculation formula for a certain asset subsector and category
 * @param {string} subsector The subsector of the asset
 * @param {string} category The category of the asset
 * @param {string} type The type of the calculation (ex. 'loss', 'damage')
 */
export function getFormula(subsector, category, type) {
  let formulaFirstPart = '/'
  let sign = ''
  let formulaSecondPart = ''
  let secondSign = ''
  let formulaThirdPart = ''

  switch (subsector) {
    // Crops
    case '1':
      switch (category) {
        // Annual crops
        case '11':
          switch (type) {
            case 'damage':
              break;
            case 'loss':
              formulaFirstPart = '(Destroyed units * standard yearly income)'
              sign = '+'
              formulaSecondPart = '(Damaged units * income reduction * standard yearly income)'
              secondSign = '+'
              formulaThirdPart = '(Damaged units * recovery unit cost)'
              break;
            default:
              break;
          }
          break;
        // Perennial crops
        case '12':
          switch (type) {
            case 'damage':
              formulaFirstPart = '(Destroyed units * Replacement unit cost)'
              sign = '-'
              formulaSecondPart = 'Revenue sale damaged units'
              break;
            case 'loss':
              formulaFirstPart = '(Damaged units * years for recovery * income reduction * standard yearly income)'
              sign = '+'
              formulaSecondPart = '(Destroyed units * years for re-production * standard yearly income)'
              break;
            default:
              break;
          }
          break;
        // Items
        case '13':
          switch (type) {
            case 'damage':
              formulaFirstPart = '(Destroyed units * replacement unit cost)'
              sign = '+'
              formulaSecondPart = '(Damaged units * repair unit cost)'
              break;
            case 'loss':
              break;
            default:
              break;
          }
          break;
        default:
          break;
      }
      break;
    // Livestock
    case '2':
      switch (type) {
        case 'damage':
          formulaFirstPart = '(Lost Units * Replacement unit cost)'
          sign = '-'
          formulaSecondPart = 'Recovered value from forced slaughtering'
          break;
        case 'loss':
          formulaFirstPart = '(Lost units * standard yearly income)'
          sign = '+'
          formulaSecondPart = '(Injured units * yearly reduction * standard yearly income)'
          secondSign = '+'
          formulaThirdPart = '(Injured units * recovery cost)'
          break;
        default:
          break;
      }
      break;
    // Aquaculture
    case '3':
      switch (type) {
        case 'damage':
          formulaFirstPart = 'Completely lost * Replacement unit cost'
          break;
        case 'loss':
          formulaFirstPart = '(Lost units * standard cycle income)'
          sign = '+'
          formulaSecondPart = '(Reduced units yield * reduction share in cycle yield * standard cycle income)'
          secondSign = '+'
          formulaThirdPart = '(Reduced units yield * recovery cost units)'
          break;
        default:
          break;
      }
      break;
    // Forestry
    case '5':
      switch (type) {
        case 'damage':
          break;
        case 'loss':
          formulaFirstPart = '((Confirmed damaged units + confirmed destroyed units) * yield reduction * years until recovery * standard income per unit)'
          sign = '*'
          formulaSecondPart = '(Years until recovery * average yearly inflation)'
          secondSign = '-'
          formulaThirdPart = 'Return revenue'
          break;
        default:
          break;
      }
      break;
    // Items
    case '6':
      break;
    default:
      break;
  }

  return { formulaFirstPart, sign, formulaSecondPart, secondSign, formulaThirdPart }
}
