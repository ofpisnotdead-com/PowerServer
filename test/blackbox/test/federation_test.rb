# frozen_string_literal: true

require 'helper'

class FederationTest < Minitest::Test
  include MasterHelpers

  def teardown
    @game&.close
  end

  def test_a_heartbeat_to_one_master_is_relayed_to_its_peer
    @game = FakeServer.new(2503)
    @game.heartbeat(PEER_A, statechanged: 1)
    queried_by = [@game.next_query, @game.next_query].compact.map { |q| q[1] }
    assert_includes queried_by, PEER_A
    assert_includes queried_by, PEER_B
    assert wait_until { listed_servers(PEER_B).include?("#{SELF}:2503") }
  end

  def test_a_relay_from_a_host_that_is_not_a_master_is_ignored
    @game = FakeServer.new(2513)
    @game.send(PEER_B, "\\heartbeatbroadcast\\2513\\host\\#{SELF}\\gamename\\opflashr\\statechanged\\1")
    assert_nil @game.next_query(2)
  end

  def test_a_private_master_does_not_relay
    @game = FakeServer.new(2523)
    @game.heartbeat(MASTER, statechanged: 1)
    assert_equal MASTER, @game.next_query[1]
    assert_nil @game.next_query(2)
  end
end
