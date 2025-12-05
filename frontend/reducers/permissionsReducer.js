import actionTypes from './actionTypes.json'

export default function permissionsReducer(state = { groups: undefined, cardTitles: undefined, loading: false }, action) {
  switch (action.type) {
    case actionTypes.GETTING_THE_PERMISSIONS:
      return { ...state, loading: true }
    case actionTypes.GOT_THE_GROUPS_PER_USER:
      return { ...state, loading: false, groups: action.payload.groups }
    case actionTypes.GOT_THE_CARDS:
      return { ...state, loading: false, cardTitles: action.payload.cardTitles }
    case actionTypes.FAILED_TO_GET_THE_PERMISSIONS:
      return { ...state, loading: false }
    default: return state
  }
}
