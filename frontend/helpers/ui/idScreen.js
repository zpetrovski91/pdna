import { getMainLabel } from '../labels'

const transformTheIdScreen = (labelCode, context) => {
  const idScreen = document.getElementById('identificationScreen')
  if (idScreen) {
    idScreen.innerText = getMainLabel(labelCode, context)
    idScreen.style.marginBottom = '0'
  }
}

export default transformTheIdScreen
