# frozen_string_literal: true

require 'helper'

class ConnectionLimitTest < Minitest::Test
  include MasterHelpers

  def closed?(socket)
    socket.read_nonblock(1024) while true
  rescue IO::WaitReadable
    false
  rescue EOFError, Errno::ECONNRESET
    true
  end

  def test_too_many_open_connections_closes_them_and_bans_the_client
    sockets = Array.new(4) { TCPSocket.new(CONNECTIONS, 28_900) }
    sleep 1
    assert sockets.none? { |s| closed?(s) }

    sockets << TCPSocket.new(CONNECTIONS, 28_900)
    assert wait_until(5) { sockets.all? { |s| closed?(s) } }

    late = TCPSocket.new(CONNECTIONS, 28_900)
    assert wait_until(5) { closed?(late) }
  ensure
    sockets&.each(&:close)
    late&.close
  end
end
