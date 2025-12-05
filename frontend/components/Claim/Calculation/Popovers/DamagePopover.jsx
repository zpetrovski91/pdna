import { React, PropTypes } from 'perun-core'
import { Popover } from '../../../Misc'
import { getFormula } from '../utils'
import { getMainLabel } from '../../../../helpers/labels'
import { getDynamicKey } from '../../../../helpers/utils'

const DamagePopover = ({ damage, children, context, calculation: { assetType } }) => {
  let randomId = getDynamicKey()
  const damageCostDetailsLabel = getMainLabel('damage_cost_details', context)
  const id = `damage-${randomId}`

  return (
    <Popover type={id} trigger='click' rootClose delay={{ show: 150 }} title={damageCostDetailsLabel} content={<div className='text-center d-flex flex-column'>
      <span className='formula-first-part'>{damage ? damage : "/"}</span>
    </div>
    }>
      {children}
    </Popover>
  )
}

DamagePopover.propTypes = {
  children: PropTypes.oneOfType([
    PropTypes.element,
    PropTypes.func
  ]).isRequired,
  context: PropTypes.object.isRequired,
  calculation: PropTypes.object
}

export default DamagePopover
