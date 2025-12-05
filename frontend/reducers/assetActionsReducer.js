import actionTypes from './actionTypes.json'

export default function assetActionsReducer(state = { isPending: false }, action) {
  switch (action.type) {
    case actionTypes.ASSET_REMOVAL_IS_PENDING:
      return { ...state, isPending: true }
    case actionTypes.ASSET_REMOVAL_SUCCEEDED:
    case actionTypes.ASSET_REMOVAL_FAILED:
      return { ...state, isPending: false }
    default: return state
  }
}
