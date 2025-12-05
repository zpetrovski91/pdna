import actionTypes from './actionTypes.json';

const initialState = {
  isValuationClicked: false,
};

export default function buttonValuationReducer(state = initialState, action) {
  switch (action.type) {
    case actionTypes.TOGGLE_BUTTON_CASE_VALUATION:
      return { ...state, isValuationClicked: !state.isValuationClicked };
    case actionTypes.RESET_BUTTON_CASE_VALUATION:
      return { ...state, isValuationClicked: false };
    default:
      return state;
  }
}