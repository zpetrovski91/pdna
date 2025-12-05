import actionTypes from './actionTypes.json'

export default function assetCategoriesReducer(state = { categories: {} }, action) {
  switch (action.type) {
    case actionTypes.GOT_THE_ASSET_CATEGORIES:
      return { ...state, categories: action.payload }
    case actionTypes.RESET_THE_ASSET_CATEGORIES:
      return { ...state, categories: {} }
    default: return state
  }
}
