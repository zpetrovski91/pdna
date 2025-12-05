import { React, PropTypes, elements } from 'perun-core'
const { ReactBootstrap } = elements
const { OverlayTrigger, Popover: PopoverHolder } = ReactBootstrap

const Popover = (props) => {
  const id = `${props.type}-popover`
  const popover = <PopoverHolder id={id}>
    <PopoverHolder.Title className='text-center text-white font-weight-bold'>{props.title}</PopoverHolder.Title>
    <PopoverHolder.Content>{props.content}</PopoverHolder.Content>
  </PopoverHolder>

  return <OverlayTrigger key={id} {...props} overlay={popover}>
    {props.children}
  </OverlayTrigger>
}

Popover.defaultProps = {
  type: 'basic',
  trigger: ['hover', 'focus'],
  placement: 'top'
}

Popover.propTypes = {
  children: PropTypes.oneOfType([
    PropTypes.element,
    PropTypes.func
  ]).isRequired,
  title: PropTypes.string,
  content: PropTypes.oneOfType([
    PropTypes.element,
    PropTypes.func,
    PropTypes.string
  ]),
  type: PropTypes.string,
  trigger: PropTypes.oneOfType([
    PropTypes.string,
    PropTypes.array
  ]),
  rootClose: PropTypes.bool,
  delay: PropTypes.oneOfType([
    PropTypes.number,
    PropTypes.shape({
      show: PropTypes.number,
      hide: PropTypes.number
    })
  ]),
  placement: PropTypes.string
}

export default Popover
