import actionTypes from './actionTypes.json'

export default function searchModalReducer(state = { shouldSearchModalCloseOnEsc: true }, action) {
  switch (action.type) {
    case actionTypes.SHOULD_SEARCH_MODAL_CLOSE_ON_ESC:
      return { ...state, shouldSearchModalCloseOnEsc: action.payload }
    default: return state
  }
}
