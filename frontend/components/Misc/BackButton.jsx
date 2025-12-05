import { React, PropTypes, createHashHistory } from 'perun-core'
import { getMainLabel } from '../../helpers/labels'
import { strcmp } from '../../helpers/utils'
import icons from '../../svg/icons'

const BackButton = ({ id, to, containerClassName, buttonClassName }, context) => {
  const hashHistory = createHashHistory()
  const backLabel = getMainLabel('back', context)
  let buttonClassNames = ['btn back-btn-main']
  if (buttonClassName) {
    buttonClassNames.push(` ${buttonClassName}`)
  }
  const onClick = () => {
    if (strcmp(to, 'back')) {
      hashHistory.goBack()
    } else {
      hashHistory.push(to)
    }
  }
  return <div id={`back-to-${id}`} {...containerClassName && { className: containerClassName }}>
    <button id={id} className={buttonClassNames.join('')} title={backLabel} onClick={onClick}>{icons.back}{backLabel}</button>
  </div>
}

BackButton.contextTypes = {
  intl: PropTypes.object.isRequired
}

BackButton.propTypes = {
  to: PropTypes.string.isRequired,
  id: PropTypes.string.isRequired,
  containerClassName: PropTypes.string,
  buttonClassName: PropTypes.string
}

export default BackButton
