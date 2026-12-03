// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._


/** controller class */
class Controller extends Module{

  val io = IO(new Bundle {
    //TODO: Define IO ports of a the component as stated in the documentation
    val rxd = Input(Bool())
    val reset = Input(Bool())

    val count = Input(UInt(4.W))

    val counterEnable = Output(Bool())
    val counterClear = Output(Bool())
    val shiftEnable = Output(Bool())
    val valid = Output(Bool())
    })

  // internal variables
  // TODO: Define internal variables (registers and/or wires), if needed

  val idle :: receiving :: done :: Nil = Enum(3) //finite state definition
  val state = RegInit(idle) //current state or variable which always remembers which state we are in

  // Default control signals
  io.counterEnable := false.B
  io.counterClear := false.B
  io.shiftEnable := false.B
  io.valid := false.B

  // Reset handling
  when(io.reset) {
    state := idle
    io.counterEnable := false.B
    io.counterClear := true.B
    io.shiftEnable := false.B
    io.valid := false.B
  }.otherwise {

    switch(state) {

      // --------------------------------
      // IDLE: Wait for start bit
      // --------------------------------
      is(idle) {

        io.counterClear := true.B

        when(!io.rxd) {
          state := receiving
        }
      }

      // --------------------------------
      // RECEIVING: Collect 8 data bits
      // --------------------------------
      is(receiving) {

        io.counterEnable := true.B
        io.shiftEnable := true.B

        // Counter is 7 before the eighth bit
        when(io.count === 7.U) {
          state := done
        }
      }

      // --------------------------------
      // DONE: Byte received
      // --------------------------------
      is(done) {

        io.counterClear := true.B
        io.valid := true.B

        // Check for an immediately following start bit
        when(!io.rxd) {
          state := receiving
        }.otherwise {
          state := idle
        }
      }
    }
  }


}


/** counter class
 * helps us keep track of how many bits have come, but adding 1 everytime we shiftin a new bit
*/
class Counter extends Module {
  val io = IO(new Bundle {
    val enable = Input(Bool())
    val clear  = Input(Bool())
    val count  = Output(UInt(4.W))
  })

  val counter = RegInit(0.U(4.W)) //counts 0..8, so we need 4 bits (8 is binary 1000)

  when(io.clear) {
    counter := 0.U
  }.elsewhen(io.enable) {
    counter := counter + 1.U //adds one to the current counter value on the next clock.
  }

  // Connect internal counter to output
  io.count := counter
}

/** shift register class */
class ShiftRegister extends Module {

  val io = IO(new Bundle {
    val rxd    = Input(Bool()) // incoming serial bit, at =0 start, move to receving
    val enable = Input(Bool()) // tells the register when to shift
    val data   = Output(UInt(8.W)) //final output (8bit data)
  })

  // Store the received bits
  /*
  RegInit = a register with initial values
  0.U = unsigned hardware integer with value 0
  8.W = 8 bits wide.
  */
  val reg = RegInit(0.U(8.W))

  // Shift left and insert the incoming bit
  when(io.enable) {
    /*
    #reg(6,0)
    reg had 8bit (0-7), reg(6,0) tells us to consider from bit 6 to bit 0
    eg if the bit is 10011001, reg(6,0) gives 0011001 (ignores the leftmost bit)

    #Cat() = concatenate, adds io.rxd to the right of reg.
    since reg is defined as 8 bit wide, reg(6,0) is 7 bit and io.rxd addsand becomes 8 bit
    */
    reg := Cat(reg(6, 0), io.rxd)
  }

  // Connect register to output
  io.data := reg
}

/**
  * The last warm-up task deals with a more complex component. Your goal is to design a serial receiver.
  * It scans an input line (“serial bus”) named rxd for serial transmissions of data bytes. A transmission
  * begins with a start bit ‘0’ followed by 8 data bits. The most significant bit (MSB) is transmitted first.
  * There is no parity bit and no stop bit. After the last data bit has been transferred a new transmission
  * (beginning with a start bit, ‘0’) may immediately follow. If there is no new transmission the bus line
  * goes high (‘1’, this is considered the “idle” bus signal). In this case the receiver waits until the next
  * transmission begins. The outputs of the design are an 8-bit parallel data signal and a valid signal.
  * The valid signal goes high (‘1’) for one clock cycle after the last serial bit has been transmitted,
  * indicating that a new data byte is ready.
  */
class ReadSerial extends Module{

  val io = IO(new Bundle {
    /*
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val rxd = Input(Bool())
    val reset = Input(Bool())
    val data = Output(UInt(8.W))
    val valid = Output(Bool())
    })


  // instanciation of modules
  /*
   * TODO: Instanciate the modules that you need
   */
  val counter = Module(new Counter)
  val shiftRegister = Module(new ShiftRegister)
  val controller = Module(new Controller)
  // connections between modules
  /*
   * TODO: connect the signals between the modules
   */
  controller.io.rxd := io.rxd
  controller.io.reset := io.reset

  // Counter connections
  controller.io.count := counter.io.count

  // Controller connections
  counter.io.enable := controller.io.counterEnable
  counter.io.clear := controller.io.counterClear

  // ShiftRegister connections
  shiftRegister.io.rxd := io.rxd
  shiftRegister.io.enable := controller.io.shiftEnable

  /*
   * TODO: Describe output behaviour based on the input values and the internal signals
   */
  // External outputs
  io.data := shiftRegister.io.data
  io.valid := controller.io.valid


}