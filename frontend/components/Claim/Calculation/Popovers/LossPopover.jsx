import { React, PropTypes } from 'perun-core'
import { Popover } from '../../../Misc'
import { getMainLabel } from '../../../../helpers/labels'
import { getDynamicKey } from '../../../../helpers/utils'

const LossPopover = ({ loss, children, context, calculation: { assetType } }) => {
  let randomId = getDynamicKey()
  const lossCostDetailsLabel = getMainLabel('loss_cost_details', context)
  const id = `loss-${randomId}`

  return (
    <Popover type={id} trigger='click' rootClose delay={{ show: 150 }} title={lossCostDetailsLabel} content={<div className='text-center d-flex flex-column'>
      <span className='formula-first-part'>{loss ? loss : "/"}</span>
    </div>
    }>
      {children}
    </Popover>
  )
}

LossPopover.propTypes = {
  children: PropTypes.oneOfType([
    PropTypes.element,
    PropTypes.func
  ]).isRequired,
  context: PropTypes.object.isRequired,
  calculation: PropTypes.object
}

export default LossPopover
