import actionTypes from './actionTypes.json'

const initialState = { assetClaimWithAssetTypes: [], loading: false }
export default function assetClaimWithTypesReducer(state = initialState, action) {
  switch (action.type) {
    case actionTypes.GETTING_THE_ASSET_TYPE_PER_ASSET_CLAIM:
      return { ...state, loading: true }
    case actionTypes.GOT_AN_ASSET_CLAIM_WITH_ITS_TYPES:
      return { ...state, assetClaimWithAssetTypes: action.payload }
    case actionTypes.GOT_EVERY_ASSET_CLAIM_WITH_ITS_TYPES:
    case actionTypes.GOT_THE_AVAILABLE_ASSET_CLAIMS_WITH_THEIR_TYPES:
      return { ...state, loading: false }
    case actionTypes.FAILED_TO_GET_THE_ASSET_CLAIMS_WITH_TYPES:
    case actionTypes.RESET_THE_ASSET_CLAIMS_WITH_TYPES:
      return { ...state, assetClaimWithAssetTypes: [] }
    default: return state
  }
}
